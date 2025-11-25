package com.liu.sportnews.Service;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.util.Log;

import com.liu.sportnews.utils.Config;

import java.util.ArrayList;
import java.util.Locale;

/**
 * 语音交互服务类
 * 支持语音指令浏览新闻、发布评论及查询天气等操作
 */
public class VoiceService extends Service implements RecognitionListener, TextToSpeech.OnInitListener {

    private static final String TAG = "VoiceService";

    private SpeechRecognizer speechRecognizer;
    private TextToSpeech textToSpeech;
    private VoiceBinder binder = new VoiceBinder();

    // 语音指令类型
    public static final int COMMAND_NEWS = 1;
    public static final int COMMAND_COMMENT = 2;
    public static final int COMMAND_WEATHER = 3;
    public static final int COMMAND_UNKNOWN = 0;

    // 语音识别状态
    private boolean isListening = false;
    // 是否正在等待用户输入评论
    private boolean isWaitingForComment = false;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "VoiceService onCreate");

        // 初始化语音识别
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        speechRecognizer.setRecognitionListener(this);

        // 初始化文本转语音
        textToSpeech = new TextToSpeech(this, this);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "VoiceService onDestroy");

        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }

        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
    }

    /**
     * 开始语音识别
     */
    public void startListening() {
        if (isListening) {
            Log.d(TAG, "Already listening");
            return;
        }

        Log.d(TAG, "Start listening");
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "请说话...");

        speechRecognizer.startListening(intent);
        isListening = true;
    }

    /**
     * 停止语音识别
     */
    public void stopListening() {
        if (isListening) {
            Log.d(TAG, "Stop listening");
            speechRecognizer.stopListening();
            isListening = false;
        }
    }

    /**
     * 语音合成（朗读文本）
     * @param text 要朗读的文本
     */
    public void speakText(String text) {
        if (textToSpeech != null && !textToSpeech.isSpeaking()) {
            textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    /**
     * 解析语音指令
     * @param commandText 语音指令文本
     * @return 指令类型
     */
    public int parseCommand(String commandText) {
        if (commandText == null) {
            return COMMAND_UNKNOWN;
        }

        commandText = commandText.toLowerCase();

        if (commandText.contains("新闻") || commandText.contains("浏览") || commandText.contains("查看")) {
            return COMMAND_NEWS;
        } else if (commandText.contains("评论") || commandText.contains("发表") || commandText.contains("回复")) {
            return COMMAND_COMMENT;
        } else if (commandText.contains("天气") || commandText.contains("温度") || commandText.contains("预报")) {
            return COMMAND_WEATHER;
        }

        return COMMAND_UNKNOWN;
    }

    /**
     * 处理语音指令
     * @param commandText 语音指令文本
     */
    public void handleCommand(String commandText) {
        int commandType = parseCommand(commandText);

        switch (commandType) {
            case COMMAND_NEWS:
                handleNewsCommand(commandText);
                break;
            case COMMAND_COMMENT:
                handleCommentCommand(commandText);
                break;
            case COMMAND_WEATHER:
                handleWeatherCommand(commandText);
                break;
            default:
                speakText("抱歉，我听不懂您的指令，请重新说一遍。");
                break;
        }
    }

    /**
     * 处理新闻相关指令
     * @param commandText 语音指令文本
     */
    private void handleNewsCommand(String commandText) {
        // 获取最新新闻
        speakText("正在为您获取最新新闻...");
        OkHttpUtils.get()
                .url(Config.NEWS_URL)
                .addParams("key", Config.NEWS_KEY)
                .addParams("type", "top")
                .build()
                .execute(new StringCallback() {
                    @Override
                    public void onError(Call call, Exception e, int id) {
                        speakText("获取新闻失败，请稍后重试。");
                    }

                    @Override
                    public void onResponse(String response, int id) {
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            int errorCode = jsonObject.getInt("error_code");
                            if (errorCode == 0) {
                                JSONArray resultArray = jsonObject.getJSONObject("result").getJSONArray("data");
                                if (resultArray.length() > 0) {
                                    JSONObject newsObject = resultArray.getJSONObject(0);
                                    String title = newsObject.getString("title");
                                    String date = newsObject.getString("date");
                                    speakText("最新新闻：" + title + "，发布时间：" + date);
                                } else {
                                    speakText("暂时没有最新新闻。");
                                }
                            } else {
                                speakText("获取新闻失败，请稍后重试。");
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            speakText("获取新闻失败，请稍后重试。");
                        }
                    }
                });
    }

    /**
     * 处理评论相关指令
     * @param commandText 语音指令文本
     */
    private void handleCommentCommand(String commandText) {
        // 请用户说出评论内容
        speakText("请说出您想发表的评论内容。");
        // 重新启动语音识别，获取评论内容
        startListening();
        isWaitingForComment = true;
    }

    /**
     * 处理天气相关指令
     * @param commandText 语音指令文本
     */
    private void handleWeatherCommand(String commandText) {
        // 获取当前城市
        String city = SharedPreferencesUtils.getString(this, Config.CITY, "北京");
        speakText("正在为您查询" + city + "的天气...");
        // 调用天气API获取天气信息
        OkHttpUtils.get()
                .url(Config.WEATHER_URL + city + Config.WEATHER_KEY)
                .build()
                .execute(new StringCallback() {
                    @Override
                    public void onError(Call call, Exception e, int id) {
                        speakText("查询天气失败，请稍后重试。");
                    }

                    @Override
                    public void onResponse(String response, int id) {
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            int errorCode = jsonObject.getInt("error_code");
                            if (errorCode == 0) {
                                JSONArray resultArray = jsonObject.getJSONArray("result");
                                if (resultArray.length() > 0) {
                                    JSONObject weatherObject = resultArray.getJSONObject(0);
                                    String weather = weatherObject.getString("weather");
                                    String temperature = weatherObject.getString("temperature");
                                    String wind = weatherObject.getString("wind");
                                    speakText(city + "今天的天气：" + weather + "，温度：" + temperature + "，风力：" + wind);
                                } else {
                                    speakText("暂时无法查询到天气信息。");
                                }
                            } else {
                                speakText("查询天气失败，请稍后重试。");
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            speakText("查询天气失败，请稍后重试。");
                        }
                    }
                });
    }

    // 语音识别回调方法
    @Override
    public void onReadyForSpeech(Bundle params) {
        Log.d(TAG, "onReadyForSpeech");
    }

    @Override
    public void onBeginningOfSpeech() {
        Log.d(TAG, "onBeginningOfSpeech");
    }

    @Override
    public void onRmsChanged(float rmsdB) {
        Log.d(TAG, "onRmsChanged: " + rmsdB);
    }

    @Override
    public void onBufferReceived(byte[] buffer) {
        Log.d(TAG, "onBufferReceived");
    }

    @Override
    public void onEndOfSpeech() {
        Log.d(TAG, "onEndOfSpeech");
        isListening = false;
    }

    @Override
    public void onError(int error) {
        Log.d(TAG, "onError: " + error);
        isListening = false;

        String errorMessage = "语音识别失败，请重试。";
        switch (error) {
            case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
            case SpeechRecognizer.ERROR_NETWORK:
                errorMessage = "网络异常，请检查网络连接。";
                break;
            case SpeechRecognizer.ERROR_AUDIO:
                errorMessage = "音频异常，请检查麦克风。";
                break;
            case SpeechRecognizer.ERROR_SERVER:
                errorMessage = "服务器异常，请稍后重试。";
                break;
            case SpeechRecognizer.ERROR_CLIENT:
                errorMessage = "客户端异常，请重试。";
                break;
            case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                errorMessage = "说话时间过长，请重试。";
                break;
            case SpeechRecognizer.ERROR_NO_MATCH:
                errorMessage = "没有匹配的语音，请重试。";
                break;
            case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
                errorMessage = "语音识别器繁忙，请稍后重试。";
                break;
            case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                errorMessage = "没有麦克风权限，请在设置中开启。";
                break;
        }

        speakText(errorMessage);
    }

    @Override
    public void onResults(Bundle results) {
        Log.d(TAG, "onResults");
        isListening = false;

        ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        if (matches != null && !matches.isEmpty()) {
            String commandText = matches.get(0);
            Log.d(TAG, "Recognized text: " + commandText);
            
            if (isWaitingForComment) {
                // 处理用户评论内容
                handleUserComment(commandText);
                isWaitingForComment = false;
            } else {
                // 解析指令
                handleCommand(commandText);
            }
        } else {
            speakText("没有识别到语音，请重试。");
        }
    }

    /**
     * 处理用户评论内容
     * @param comment 评论内容
     */
    private void handleUserComment(String comment) {
        // 这里可以实现将评论发布到服务器的逻辑
        // 假设当前有新闻ID，实际应用中需要根据当前浏览的新闻来获取
        String newsId = "123456";
        OkHttpUtils.post()
                .url(Config.LOCAL_URL)
                .addParams(Config.ACTION, Config.ACTION_COMMENTS)
                .addParams("username", Config.login_name)
                .addParams("news_id", newsId)
                .addParams("comment", comment)
                .build()
                .execute(new StringCallback() {
                    @Override
                    public void onError(Call call, Exception e, int id) {
                        speakText("发布评论失败，请稍后重试。");
                    }

                    @Override
                    public void onResponse(String response, int id) {
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            int status = jsonObject.getInt("status");
                            if (status == 1) {
                                speakText("评论发布成功。");
                            } else {
                                speakText("发布评论失败，请稍后重试。");
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            speakText("发布评论失败，请稍后重试。");
                        }
                    }
                });
    }

    @Override
    public void onPartialResults(Bundle partialResults) {
        Log.d(TAG, "onPartialResults");
    }

    @Override
    public void onEvent(int eventType, Bundle params) {
        Log.d(TAG, "onEvent: " + eventType);
    }

    // 文本转语音初始化回调
    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = textToSpeech.setLanguage(Locale.CHINA);
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e(TAG, "Language not supported");
                speakText("语音合成不支持当前语言。");
            }
        } else {
            Log.e(TAG, "TextToSpeech initialization failed");
            speakText("语音合成初始化失败。");
        }
    }

    /**
     * 语音服务Binder
     */
    public class VoiceBinder extends Binder {
        public VoiceService getService() {
            return VoiceService.this;
        }
    }
}
