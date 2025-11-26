package com.liu.sportnews;

import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.liu.sportnews.bean.ResultMsgBean;
import com.liu.sportnews.utils.Config;
import com.zhy.http.okhttp.OkHttpUtils;
import com.zhy.http.okhttp.callback.StringCallback;

import java.util.ArrayList;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;
import okhttp3.Call;

/**
 * 实时语音交互Activity，支持语音指令浏览新闻、发布评论及查询天气等操作
 */
public class VoiceInteractionActivity extends AppCompatActivity implements RecognitionListener {

    @BindView(R.id.voice_toolbar)
    Toolbar mToolbar;

    @BindView(R.id.btn_start_listening)
    Button mBtnStartListening;

    @BindView(R.id.btn_stop_listening)
    Button mBtnStopListening;

    @BindView(R.id.tv_voice_result)
    TextView mTvVoiceResult;

    @BindView(R.id.tv_response)
    TextView mTvResponse;

    private SpeechRecognizer mSpeechRecognizer;
    private Intent mRecognizerIntent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_voice_interaction);
        ButterKnife.bind(this);

        mToolbar.setTitle("语音交互");
        setSupportActionBar(mToolbar);
        mToolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // 初始化语音识别器
        mSpeechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        mSpeechRecognizer.setRecognitionListener(this);

        // 初始化识别意图
        mRecognizerIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        mRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        mRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.CHINESE.toString());
        mRecognizerIntent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);

        setListener();
    }

    private void setListener() {
        mBtnStartListening.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mSpeechRecognizer.startListening(mRecognizerIntent);
                mTvVoiceResult.setText("正在听...");
                mBtnStartListening.setEnabled(false);
                mBtnStopListening.setEnabled(true);
            }
        });

        mBtnStopListening.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mSpeechRecognizer.stopListening();
                mBtnStartListening.setEnabled(true);
                mBtnStopListening.setEnabled(false);
            }
        });
    }

    @Override
    public void onReadyForSpeech(Bundle params) {
        Toast.makeText(this, "请开始说话", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBeginningOfSpeech() {
    }

    @Override
    public void onRmsChanged(float rmsdB) {
    }

    @Override
    public void onBufferReceived(byte[] buffer) {
    }

    @Override
    public void onEndOfSpeech() {
        mBtnStartListening.setEnabled(true);
        mBtnStopListening.setEnabled(false);
    }

    @Override
    public void onError(int error) {
        String errorMessage = getErrorText(error);
        mTvVoiceResult.setText("识别错误: " + errorMessage);
        mBtnStartListening.setEnabled(true);
        mBtnStopListening.setEnabled(false);
    }

    @Override
    public void onResults(Bundle results) {
        ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (matches != null && !matches.isEmpty()) {
            String voiceText = matches.get(0);
            mTvVoiceResult.setText("你说: " + voiceText);
            handleVoiceCommand(voiceText);
        }
    }

    @Override
    public void onPartialResults(Bundle partialResults) {
    }

    @Override
    public void onEvent(int eventType, Bundle params) {
    }

    /**
     * 处理语音指令
     * @param command 语音指令文本
     */
    private void handleVoiceCommand(String command) {
        if (TextUtils.isEmpty(command)) {
            return;
        }

        command = command.toLowerCase();
        String response = "";

        if (command.contains("新闻") || command.contains("头条")) {
            // 打开新闻主页
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            response = "正在打开新闻主页...";
        } else if (command.contains("推荐") || command.contains("感兴趣")) {
            // 打开推荐页面
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            response = "正在打开推荐页面...";
        } else if (command.contains("天气") || command.contains("气温")) {
            // 打开天气页面
            Intent intent = new Intent(this, WeatherActivity.class);
            startActivity(intent);
            response = "正在打开天气页面...";
        } else if (command.contains("评论") || command.contains("发表")) {
            // 打开发布评论页面
            response = "请先选择要评论的新闻...";
        } else if (command.contains("收藏") || command.contains("保存")) {
            // 收藏当前新闻
            response = "请先选择要收藏的新闻...";
        } else {
            // 其他指令，交给图灵机器人处理
            getRobotResponse(command);
            return;
        }

        mTvResponse.setText("机器人: " + response);
    }

    /**
     * 获取图灵机器人的响应
     * @param question 用户问题
     */
    private void getRobotResponse(String question) {
        String url = Config.TULING_URL;
        String appKey = Config.ROBOT_KEY;
        OkHttpUtils.post()
                .url(url)
                .addParams("key", appKey)
                .addParams("info", question)
                .build().execute(new StringCallback() {
            @Override
            public void onError(Call call, Exception e, int id) {
                mTvResponse.setText("机器人: 消息返回失败");
            }

            @Override
            public void onResponse(String response, int id) {
                Gson gson = new Gson();
                ResultMsgBean result = gson.fromJson(response, ResultMsgBean.class);
                mTvResponse.setText("机器人: " + result.text);
            }
        });
    }

    /**
     * 获取语音识别错误信息
     * @param errorCode 错误代码
     * @return 错误信息
     */
    private String getErrorText(int errorCode) {
        String message;
        switch (errorCode) {
            case SpeechRecognizer.ERROR_AUDIO:
                message = "音频错误";
                break;
            case SpeechRecognizer.ERROR_CLIENT:
                message = "客户端错误";
                break;
            case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                message = "权限不足";
                break;
            case SpeechRecognizer.ERROR_NETWORK:
                message = "网络错误";
                break;
            case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
                message = "网络超时";
                break;
            case SpeechRecognizer.ERROR_NO_MATCH:
                message = "没有匹配的结果";
                break;
            case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
                message = "识别器忙";
                break;
            case SpeechRecognizer.ERROR_SERVER:
                message = "服务器错误";
                break;
            case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                message = "语音超时";
                break;
            default:
                message = "未知错误";
                break;
        }
        return message;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mSpeechRecognizer != null) {
            mSpeechRecognizer.destroy();
        }
    }
}
