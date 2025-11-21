package com.liu.sportnews.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.liu.sportnews.bean.NewsBean.NewsDetailList;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户行为工具类，用于记录和分析用户的浏览历史、收藏和点赞记录
 */
public class UserBehaviorUtils {

    private static final String SP_KEY_USER_BEHAVIOR = "user_behavior";
    private static final String KEY_BROWSING_HISTORY = "browsing_history";
    private static final String KEY_FAVORITES = "favorites";
    private static final String KEY_LIKES = "likes";
    private static final String KEY_INTEREST_TAGS = "interest_tags";

    // 最大历史记录数
    private static final int MAX_HISTORY_COUNT = 50;

    /**
     * 记录用户浏览历史
     * @param context 上下文
     * @param news 新闻数据
     */
    public static void recordBrowsingHistory(Context context, NewsDetailList news) {
        if (context == null || news == null) return;

        SharedPreferences sp = context.getSharedPreferences(SP_KEY_USER_BEHAVIOR, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        Gson gson = new Gson();

        // 获取现有历史记录
        String historyJson = sp.getString(KEY_BROWSING_HISTORY, "");
        Type type = new TypeToken<List<NewsDetailList>>() {}.getType();
        List<NewsDetailList> historyList = gson.fromJson(historyJson, type);

        if (historyList == null) {
            historyList = new ArrayList<>();
        }

        // 移除已存在的相同新闻（避免重复）
        for (int i = 0; i < historyList.size(); i++) {
            if (historyList.get(i).uniquekey.equals(news.uniquekey)) {
                historyList.remove(i);
                break;
            }
        }

        // 添加到历史记录开头
        historyList.add(0, news);

        // 限制历史记录数量
        if (historyList.size() > MAX_HISTORY_COUNT) {
            historyList = historyList.subList(0, MAX_HISTORY_COUNT);
        }

        // 保存回SharedPreferences
        String newHistoryJson = gson.toJson(historyList);
        editor.putString(KEY_BROWSING_HISTORY, newHistoryJson);
        editor.apply();

        // 更新用户兴趣标签
        updateInterestTags(context, news);
    }

    /**
     * 获取用户浏览历史
     * @param context 上下文
     * @return 浏览历史列表
     */
    public static List<NewsDetailList> getBrowsingHistory(Context context) {
        if (context == null) return new ArrayList<>();

        SharedPreferences sp = context.getSharedPreferences(SP_KEY_USER_BEHAVIOR, Context.MODE_PRIVATE);
        String historyJson = sp.getString(KEY_BROWSING_HISTORY, "");
        Gson gson = new Gson();
        Type type = new TypeToken<List<NewsDetailList>>() {}.getType();
        List<NewsDetailList> historyList = gson.fromJson(historyJson, type);

        return historyList != null ? historyList : new ArrayList<>();
    }

    /**
     * 记录用户收藏
     * @param context 上下文
     * @param news 新闻数据
     */
    public static void recordFavorite(Context context, NewsDetailList news) {
        if (context == null || news == null) return;

        SharedPreferences sp = context.getSharedPreferences(SP_KEY_USER_BEHAVIOR, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        Gson gson = new Gson();

        // 获取现有收藏记录
        String favoriteJson = sp.getString(KEY_FAVORITES, "");
        Type type = new TypeToken<List<NewsDetailList>>() {}.getType();
        List<NewsDetailList> favoriteList = gson.fromJson(favoriteJson, type);

        if (favoriteList == null) {
            favoriteList = new ArrayList<>();
        }

        // 移除已存在的相同新闻（避免重复）
        for (int i = 0; i < favoriteList.size(); i++) {
            if (favoriteList.get(i).uniquekey.equals(news.uniquekey)) {
                favoriteList.remove(i);
                break;
            }
        }

        // 添加到收藏列表
        favoriteList.add(news);

        // 保存回SharedPreferences
        String newFavoriteJson = gson.toJson(favoriteList);
        editor.putString(KEY_FAVORITES, newFavoriteJson);
        editor.apply();

        // 更新用户兴趣标签
        updateInterestTags(context, news);
    }

    /**
     * 取消用户收藏
     * @param context 上下文
     * @param news 新闻数据
     */
    public static void cancelFavorite(Context context, NewsDetailList news) {
        if (context == null || news == null) return;

        SharedPreferences sp = context.getSharedPreferences(SP_KEY_USER_BEHAVIOR, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        Gson gson = new Gson();

        // 获取现有收藏记录
        String favoriteJson = sp.getString(KEY_FAVORITES, "");
        Type type = new TypeToken<List<NewsDetailList>>() {}.getType();
        List<NewsDetailList> favoriteList = gson.fromJson(favoriteJson, type);

        if (favoriteList != null) {
            // 移除相同新闻
            for (int i = 0; i < favoriteList.size(); i++) {
                if (favoriteList.get(i).uniquekey.equals(news.uniquekey)) {
                    favoriteList.remove(i);
                    break;
                }
            }

            // 保存回SharedPreferences
            String newFavoriteJson = gson.toJson(favoriteList);
            editor.putString(KEY_FAVORITES, newFavoriteJson);
            editor.apply();
        }
    }

    /**
     * 获取用户收藏列表
     * @param context 上下文
     * @return 收藏列表
     */
    public static List<NewsDetailList> getFavorites(Context context) {
        if (context == null) return new ArrayList<>();

        SharedPreferences sp = context.getSharedPreferences(SP_KEY_USER_BEHAVIOR, Context.MODE_PRIVATE);
        String favoriteJson = sp.getString(KEY_FAVORITES, "");
        Gson gson = new Gson();
        Type type = new TypeToken<List<NewsDetailList>>() {}.getType();
        List<NewsDetailList> favoriteList = gson.fromJson(favoriteJson, type);

        return favoriteList != null ? favoriteList : new ArrayList<>();
    }

    /**
     * 记录用户点赞
     * @param context 上下文
     * @param news 新闻数据
     */
    public static void recordLike(Context context, NewsDetailList news) {
        if (context == null || news == null) return;

        SharedPreferences sp = context.getSharedPreferences(SP_KEY_USER_BEHAVIOR, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        Gson gson = new Gson();

        // 获取现有点赞记录
        String likeJson = sp.getString(KEY_LIKES, "");
        Type type = new TypeToken<List<NewsDetailList>>() {}.getType();
        List<NewsDetailList> likeList = gson.fromJson(likeJson, type);

        if (likeList == null) {
            likeList = new ArrayList<>();
        }

        // 移除已存在的相同新闻（避免重复）
        for (int i = 0; i < likeList.size(); i++) {
            if (likeList.get(i).uniquekey.equals(news.uniquekey)) {
                likeList.remove(i);
                break;
            }
        }

        // 添加到点赞列表
        likeList.add(news);

        // 保存回SharedPreferences
        String newLikeJson = gson.toJson(likeList);
        editor.putString(KEY_LIKES, newLikeJson);
        editor.apply();

        // 更新用户兴趣标签
        updateInterestTags(context, news);
    }

    /**
     * 取消用户点赞
     * @param context 上下文
     * @param news 新闻数据
     */
    public static void cancelLike(Context context, NewsDetailList news) {
        if (context == null || news == null) return;

        SharedPreferences sp = context.getSharedPreferences(SP_KEY_USER_BEHAVIOR, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        Gson gson = new Gson();

        // 获取现有点赞记录
        String likeJson = sp.getString(KEY_LIKES, "");
        Type type = new TypeToken<List<NewsDetailList>>() {}.getType();
        List<NewsDetailList> likeList = gson.fromJson(likeJson, type);

        if (likeList != null) {
            // 移除相同新闻
            for (int i = 0; i < likeList.size(); i++) {
                if (likeList.get(i).uniquekey.equals(news.uniquekey)) {
                    likeList.remove(i);
                    break;
                }
            }

            // 保存回SharedPreferences
            String newLikeJson = gson.toJson(likeList);
            editor.putString(KEY_LIKES, newLikeJson);
            editor.apply();
        }
    }

    /**
     * 获取用户点赞列表
     * @param context 上下文
     * @return 点赞列表
     */
    public static List<NewsDetailList> getLikes(Context context) {
        if (context == null) return new ArrayList<>();

        SharedPreferences sp = context.getSharedPreferences(SP_KEY_USER_BEHAVIOR, Context.MODE_PRIVATE);
        String likeJson = sp.getString(KEY_LIKES, "");
        Gson gson = new Gson();
        Type type = new TypeToken<List<NewsDetailList>>() {}.getType();
        List<NewsDetailList> likeList = gson.fromJson(likeJson, type);

        return likeList != null ? likeList : new ArrayList<>();
    }

    /**
     * 更新用户兴趣标签
     * @param context 上下文
     * @param news 新闻数据
     */
    private static void updateInterestTags(Context context, NewsDetailList news) {
        if (context == null || news == null || TextUtils.isEmpty(news.type)) return;

        SharedPreferences sp = context.getSharedPreferences(SP_KEY_USER_BEHAVIOR, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        Gson gson = new Gson();

        // 获取现有兴趣标签
        String tagsJson = sp.getString(KEY_INTEREST_TAGS, "");
        Type type = new TypeToken<Map<String, Integer>>() {}.getType();
        Map<String, Integer> interestTags = gson.fromJson(tagsJson, type);

        if (interestTags == null) {
            interestTags = new HashMap<>();
        }

        // 更新标签权重（收藏权重为3，点赞为2，浏览为1）
        int weight = 1; // 默认浏览权重

        // 检查是否已收藏
        List<NewsDetailList> favoriteList = getFavorites(context);
        for (NewsDetailList favorite : favoriteList) {
            if (favorite.uniquekey.equals(news.uniquekey)) {
                weight = 3;
                break;
            }
        }

        // 检查是否已点赞
        if (weight != 3) {
            List<NewsDetailList> likeList = getLikes(context);
            for (NewsDetailList like : likeList) {
                if (like.uniquekey.equals(news.uniquekey)) {
                    weight = 2;
                    break;
                }
            }
        }

        // 更新标签权重
        String tag = news.type;
        interestTags.put(tag, interestTags.getOrDefault(tag, 0) + weight);

        // 保存回SharedPreferences
        String newTagsJson = gson.toJson(interestTags);
        editor.putString(KEY_INTEREST_TAGS, newTagsJson);
        editor.apply();
    }

    /**
     * 获取用户兴趣标签（按权重排序）
     * @param context 上下文
     * @return 兴趣标签列表（按权重从高到低排序）
     */
    public static List<String> getInterestTags(Context context) {
        if (context == null) return new ArrayList<>();

        SharedPreferences sp = context.getSharedPreferences(SP_KEY_USER_BEHAVIOR, Context.MODE_PRIVATE);
        String tagsJson = sp.getString(KEY_INTEREST_TAGS, "");
        Gson gson = new Gson();
        Type type = new TypeToken<Map<String, Integer>>() {}.getType();
        Map<String, Integer> interestTags = gson.fromJson(tagsJson, type);

        if (interestTags == null || interestTags.isEmpty()) {
            // 默认返回热门标签
            List<String> defaultTags = new ArrayList<>();
            defaultTags.add(Config.TOP);
            defaultTags.add(Config.SHEHUI);
            defaultTags.add(Config.GUONEI);
            return defaultTags;
        }

        // 按权重排序
        List<Map.Entry<String, Integer>> entryList = new ArrayList<>(interestTags.entrySet());
        entryList.sort((o1, o2) -> o2.getValue().compareTo(o1.getValue()));

        // 提取标签
        List<String> tags = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : entryList) {
            tags.add(entry.getKey());
        }

        return tags;
    }

    /**
     * 清除所有用户行为数据
     * @param context 上下文
     */
    public static void clearAllBehaviorData(Context context) {
        if (context == null) return;

        SharedPreferences sp = context.getSharedPreferences(SP_KEY_USER_BEHAVIOR, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        editor.clear();
        editor.apply();
    }
}
