package com.liu.sportnews.utils;

import android.content.Context;

import com.liu.sportnews.bean.NewsBean;
import com.liu.sportnews.bean.NewsBean.NewsDetailList;
import com.zhy.http.okhttp.OkHttpUtils;
import com.zhy.http.okhttp.callback.StringCallback;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import okhttp3.Call;

/**
 * 新闻推荐工具类，用于根据用户兴趣偏好推荐相关新闻
 */
public class NewsRecommendationUtils {

    // 推荐新闻数量
    private static final int RECOMMENDATION_COUNT = 10;

    /**
     * 获取个性化新闻推荐
     * @param context 上下文
     * @param callback 回调接口
     */
    public static void getPersonalizedRecommendations(Context context, final RecommendationCallback callback) {
        if (context == null || callback == null) return;

        // 获取用户兴趣标签
        List<String> interestTags = UserBehaviorUtils.getInterestTags(context);
        if (interestTags.isEmpty()) {
            // 如果没有兴趣标签，返回热门新闻
            getHotNewsRecommendations(callback);
            return;
        }

        // 根据兴趣标签获取推荐新闻
        getRecommendationsByTags(interestTags, callback);
    }

    /**
     * 根据标签获取推荐新闻
     * @param tags 兴趣标签列表
     * @param callback 回调接口
     */
    private static void getRecommendationsByTags(List<String> tags, final RecommendationCallback callback) {
        if (tags.isEmpty() || callback == null) return;

        // 选择权重最高的前3个标签
        List<String> topTags = tags.subList(0, Math.min(tags.size(), 3));
        
        // 随机选择一个标签作为主要推荐标签
        Random random = new Random();
        String mainTag = topTags.get(random.nextInt(topTags.size()));

        // 调用新闻API获取该标签下的新闻
        String url = Config.REQUEST_URL + mainTag + Config.KEY + Config.APP_KEY;
        OkHttpUtils.get()
                .url(url)
                .build()
                .execute(new StringCallback() {
                    @Override
                    public void onError(Call call, Exception e, int id) {
                        callback.onFailure("获取推荐新闻失败：" + e.getMessage());
                    }

                    @Override
                    public void onResponse(String response, int id) {
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            int errorCode = jsonObject.getInt("error_code");
                            if (errorCode == 0) {
                                NewsBean newsBean = new NewsBean();
                                newsBean.result = newsBean.new NewsList();
                                newsBean.result.data = new ArrayList<>();

                                // 解析新闻数据
                                JSONObject resultObject = jsonObject.getJSONObject("result");
                                org.json.JSONArray dataArray = resultObject.getJSONArray("data");
                                for (int i = 0; i < dataArray.length(); i++) {
                                    JSONObject newsObject = dataArray.getJSONObject(i);
                                    NewsDetailList newsDetail = newsBean.new NewsDetailList();
                                    newsDetail.author_name = newsObject.getString("author_name");
                                    newsDetail.date = newsObject.getString("date");
                                    newsDetail.realtype = newsObject.optString("realtype", mainTag);
                                    newsDetail.thumbnail_pic_s = newsObject.optString("thumbnail_pic_s", "");
                                    newsDetail.thumbnail_pic_s02 = newsObject.optString("thumbnail_pic_s02", "");
                                    newsDetail.thumbnail_pic_s03 = newsObject.optString("thumbnail_pic_s03", "");
                                    newsDetail.title = newsObject.getString("title");
                                    newsDetail.type = mainTag;
                                    newsDetail.uniquekey = newsObject.getString("uniquekey");
                                    newsDetail.url = newsObject.getString("url");
                                    newsBean.result.data.add(newsDetail);
                                }

                                // 过滤并返回推荐新闻
                                List<NewsDetailList> recommendations = filterRecommendations(newsBean.result.data);
                                callback.onSuccess(recommendations);
                            } else {
                                String reason = jsonObject.getString("reason");
                                callback.onFailure("获取推荐新闻失败：" + reason);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            callback.onFailure("解析推荐新闻数据失败：" + e.getMessage());
                        }
                    }
                });
    }

    /**
     * 获取热门新闻推荐
     * @param callback 回调接口
     */
    private static void getHotNewsRecommendations(final RecommendationCallback callback) {
        if (callback == null) return;

        // 调用新闻API获取热门新闻
        String url = Config.REQUEST_URL + Config.TOP + Config.KEY + Config.APP_KEY;
        OkHttpUtils.get()
                .url(url)
                .build()
                .execute(new StringCallback() {
                    @Override
                    public void onError(Call call, Exception e, int id) {
                        callback.onFailure("获取热门新闻失败：" + e.getMessage());
                    }

                    @Override
                    public void onResponse(String response, int id) {
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            int errorCode = jsonObject.getInt("error_code");
                            if (errorCode == 0) {
                                NewsBean newsBean = new NewsBean();
                                newsBean.result = newsBean.new NewsList();
                                newsBean.result.data = new ArrayList<>();

                                // 解析新闻数据
                                JSONObject resultObject = jsonObject.getJSONObject("result");
                                org.json.JSONArray dataArray = resultObject.getJSONArray("data");
                                for (int i = 0; i < dataArray.length(); i++) {
                                    JSONObject newsObject = dataArray.getJSONObject(i);
                                    NewsDetailList newsDetail = newsBean.new NewsDetailList();
                                    newsDetail.author_name = newsObject.getString("author_name");
                                    newsDetail.date = newsObject.getString("date");
                                    newsDetail.realtype = newsObject.optString("realtype", Config.TOP);
                                    newsDetail.thumbnail_pic_s = newsObject.optString("thumbnail_pic_s", "");
                                    newsDetail.thumbnail_pic_s02 = newsObject.optString("thumbnail_pic_s02", "");
                                    newsDetail.thumbnail_pic_s03 = newsObject.optString("thumbnail_pic_s03", "");
                                    newsDetail.title = newsObject.getString("title");
                                    newsDetail.type = Config.TOP;
                                    newsDetail.uniquekey = newsObject.getString("uniquekey");
                                    newsDetail.url = newsObject.getString("url");
                                    newsBean.result.data.add(newsDetail);
                                }

                                // 过滤并返回推荐新闻
                                List<NewsDetailList> recommendations = filterRecommendations(newsBean.result.data);
                                callback.onSuccess(recommendations);
                            } else {
                                String reason = jsonObject.getString("reason");
                                callback.onFailure("获取热门新闻失败：" + reason);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            callback.onFailure("解析热门新闻数据失败：" + e.getMessage());
                        }
                    }
                });
    }

    /**
     * 过滤推荐新闻
     * @param newsList 原始新闻列表
     * @return 过滤后的推荐新闻列表
     */
    private static List<NewsDetailList> filterRecommendations(List<NewsDetailList> newsList) {
        if (newsList == null || newsList.isEmpty()) return new ArrayList<>();

        List<NewsDetailList> filteredList = new ArrayList<>();
        
        // 随机选择不重复的新闻
        Random random = new Random();
        while (filteredList.size() < RECOMMENDATION_COUNT && !newsList.isEmpty()) {
            int index = random.nextInt(newsList.size());
            NewsDetailList news = newsList.remove(index);
            filteredList.add(news);
        }

        return filteredList;
    }

    /**
     * 推荐回调接口
     */
    public interface RecommendationCallback {
        /**
         * 推荐成功
         * @param recommendations 推荐新闻列表
         */
        void onSuccess(List<NewsDetailList> recommendations);

        /**
         * 推荐失败
         * @param errorMessage 错误信息
         */
        void onFailure(String errorMessage);
    }
}
