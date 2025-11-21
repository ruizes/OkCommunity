package com.liu.sportnews.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.widget.Toast;

import com.liu.sportnews.WeatherActivity;
import com.liu.sportnews.bean.NewsBean.NewsDetailList;

import java.util.ArrayList;
import java.util.List;

/**
 * 语音交互工具类，用于实现实时语音交互功能
 */
public class VoiceInteractionUtils {

    private static final int REQUEST_CODE_VOICE = 1001;
    private static SpeechRecognizer speechRecognizer;
    private static VoiceInteractionCallback callback;

    /**
     * 初始化语音识别
     * @param context 上下文
     * @param interactionCallback 回调接口
     */
    public static void initVoiceInteraction(Context context, VoiceInteractionCallback interactionCallback) {
        if (context == null) return;

        callback = interactionCallback;
        
        // 检查设备是否支持语音识别
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            Toast.makeText(context, "设备不支持语音识别", Toast.LENGTH_SHORT).show();
            return;
        }

        // 创建SpeechRecognizer实例
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context);
        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {
                if (callback != null) {
                    callback.onListeningStart();
                }
            }

            @Override
            public void onBeginningOfSpeech() {
                // 开始说话
            }

            @Override
            public void onRmsChanged(float rmsdB) {
                // 音量变化
            }

            @Override
            public void onBufferReceived(byte[] buffer) {
                // 接收语音数据
            }

            @Override
            public void onEndOfSpeech() {
                if (callback != null) {
                    callback.onListeningStop();
                }
            }

            @Override
            public void onError(int error) {
                String errorMessage = "语音识别错误：";
                switch (error) {
                    case SpeechRecognizer.ERROR_AUDIO:
                        errorMessage += "音频错误";
                        break;
                    case SpeechRecognizer.ERROR_CLIENT:
                        errorMessage += "客户端错误";
                        break;
                    case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                        errorMessage += "权限不足";
                        break;
                    case SpeechRecognizer.ERROR_NETWORK:
                        errorMessage += "网络错误";
                        break;
                    case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
                        errorMessage += "网络超时";
                        break;
                    case SpeechRecognizer.ERROR_NO_MATCH:
                        errorMessage += "没有匹配结果";
                        break;
                    case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
                        errorMessage += "识别器繁忙";
                        break;
                    case SpeechRecognizer.ERROR_SERVER:
                        errorMessage += "服务器错误";
                        break;
                    case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                        errorMessage += "说话超时";
                        break;
                    default:
                        errorMessage += "未知错误";
                        break;
                }

                if (callback != null) {
                    callback.onError(errorMessage);
                }
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    String command = matches.get(0);
                    if (callback != null) {
                        callback.onCommandRecognized(command);
                        handleVoiceCommand(context, command);
                    }
                }
            }

            @Override
            public void onPartialResults(Bundle partialResults) {
                // 部分结果
            }

            @Override
            public void onEvent(int eventType, Bundle params) {
                // 事件
            }
        });
    }

    /**
     * 开始语音识别
     * @param context 上下文
     */
    public static void startListening(Context context) {
        if (speechRecognizer == null) {
            Toast.makeText(context, "请先初始化语音识别", Toast.LENGTH_SHORT).show();
            return;
        }

        // 创建语音识别意图
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "请说出您的指令");
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);

        // 开始识别
        speechRecognizer.startListening(intent);
    }

    /**
     * 停止语音识别
     */
    public static void stopListening() {
        if (speechRecognizer != null) {
            speechRecognizer.stopListening();
        }
    }

    /**
     * 销毁语音识别
     */
    public static void destroy() {
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
            speechRecognizer = null;
        }
        callback = null;
    }

    /**
     * 处理语音指令
     * @param context 上下文
     * @param command 语音指令
     */
    private static void handleVoiceCommand(Context context, String command) {
        if (context == null || command == null) return;

        command = command.toLowerCase().trim();

        // 浏览新闻相关指令
        if (command.contains("新闻") || command.contains("资讯")) {
            if (command.contains("推荐") || command.contains("个性化")) {
                // 获取个性化推荐新闻
                if (callback != null) {
                    callback.onGetRecommendNews();
                }
            } else if (command.contains("热门") || command.contains("top")) {
                // 获取热门新闻
                if (callback != null) {
                    callback.onGetHotNews();
                }
            } else if (command.contains("分类") || command.contains("类型")) {
                // 获取分类新闻
                String category = extractCategory(command);
                if (callback != null) {
                    callback.onGetCategoryNews(category);
                }
            } else if (command.contains("下一条") || command.contains("下一个")) {
                // 下一条新闻
                if (callback != null) {
                    callback.onNextNews();
                }
            } else if (command.contains("上一条") || command.contains("上一个")) {
                // 上一条新闻
                if (callback != null) {
                    callback.onPreviousNews();
                }
            } else {
                // 默认获取热门新闻
                if (callback != null) {
                    callback.onGetHotNews();
                }
            }
        }
        // 评论相关指令
        else if (command.contains("评论") || command.contains("留言")) {
            if (command.contains("发表") || command.contains("发布")) {
                // 发布评论
                String commentContent = extractCommentContent(command);
                if (callback != null) {
                    callback.onPublishComment(commentContent);
                }
            } else if (command.contains("查看") || command.contains("浏览")) {
                // 查看评论
                if (callback != null) {
                    callback.onViewComments();
                }
            }
        }
        // 天气相关指令
        else if (command.contains("天气") || command.contains("气温") || command.contains("温度")) {
            String city = extractCity(command);
            if (callback != null) {
                callback.onGetWeather(city);
            }
        }
        // 收藏相关指令
        else if (command.contains("收藏") || command.contains("关注")) {
            if (callback != null) {
                callback.onFavoriteNews();
            }
        }
        // 点赞相关指令
        else if (command.contains("点赞") || command.contains("喜欢")) {
            if (callback != null) {
                callback.onLikeNews();
            }
        }
        // 帮助指令
        else if (command.contains("帮助") || command.contains("功能") || command.contains("指令")) {
            showHelpInfo(context);
        }
        // 未知指令
        else {
            if (callback != null) {
                callback.onUnknownCommand(command);
            }
        }
    }

    /**
     * 提取新闻分类
     * @param command 语音指令
     * @return 新闻分类
     */
    private static String extractCategory(String command) {
        if (command.contains("社会")) {
            return Config.SHEHUI;
        } else if (command.contains("国内")) {
            return Config.GUONEI;
        } else if (command.contains("国际")) {
            return Config.GUOJI;
        } else if (command.contains("娱乐")) {
            return Config.YULE;
        } else if (command.contains("体育")) {
            return Config.TIYU;
        } else if (command.contains("军事")) {
            return Config.JUNSHI;
        } else if (command.contains("科技")) {
            return Config.KEJI;
        } else if (command.contains("财经")) {
            return Config.CAIJING;
        } else if (command.contains("时尚")) {
            return Config.SHISHANG;
        } else {
            return Config.TOP;
        }
    }

    /**
     * 提取评论内容
     * @param command 语音指令
     * @return 评论内容
     */
    private static String extractCommentContent(String command) {
        // 移除指令关键词，提取评论内容
        command = command.replace("发表评论", "")
                .replace("发布评论", "")
                .replace("评论", "")
                .replace("留言", "")
                .trim();
        return command;
    }

    /**
     * 提取城市名称
     * @param command 语音指令
     * @return 城市名称
     */
    private static String extractCity(String command) {
        // 移除指令关键词，提取城市名称
        command = command.replace("天气", "")
                .replace("气温", "")
                .replace("温度", "")
                .replace("查询", "")
                .replace("的", "")
                .trim();
        return command;
    }

    /**
     * 显示帮助信息
     * @param context 上下文
     */
    private static void showHelpInfo(Context context) {
        String helpInfo = "我可以帮您做以下操作：\n" +
                "1. 浏览新闻：如'给我看推荐新闻'、'热门新闻'、'社会新闻'\n" +
                "2. 新闻操作：如'下一条新闻'、'上一条新闻'、'收藏这条新闻'、'点赞这条新闻'\n" +
                "3. 评论相关：如'发表评论'、'查看评论'\n" +
                "4. 查询天气：如'北京天气'、'上海的温度'\n" +
                "请说出您的指令。";
        Toast.makeText(context, helpInfo, Toast.LENGTH_LONG).show();
    }

    /**
     * 语音交互回调接口
     */
    public interface VoiceInteractionCallback {
        /**
         * 开始监听
         */
        void onListeningStart();

        /**
         * 停止监听
         */
        void onListeningStop();

        /**
         * 指令识别成功
         * @param command 识别的指令
         */
        void onCommandRecognized(String command);

        /**
         * 获取推荐新闻
         */
        void onGetRecommendNews();

        /**
         * 获取热门新闻
         */
        void onGetHotNews();

        /**
         * 获取分类新闻
         * @param category 新闻分类
         */
        void onGetCategoryNews(String category);

        /**
         * 下一条新闻
         */
        void onNextNews();

        /**
         * 上一条新闻
         */
        void onPreviousNews();

        /**
         * 发布评论
         * @param comment 评论内容
         */
        void onPublishComment(String comment);

        /**
         * 查看评论
         */
        void onViewComments();

        /**
         * 获取天气
         * @param city 城市名称
         */
        void onGetWeather(String city);

        /**
         * 收藏新闻
         */
        void onFavoriteNews();

        /**
         * 点赞新闻
         */
        void onLikeNews();

        /**
         * 未知指令
         * @param command 未知指令
         */
        void onUnknownCommand(String command);

        /**
         * 错误发生
         * @param errorMessage 错误信息
         */
        void onError(String errorMessage);
    }
}
