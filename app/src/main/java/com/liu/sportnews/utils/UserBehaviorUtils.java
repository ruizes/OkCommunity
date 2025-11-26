package com.liu.sportnews.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户行为工具类，用于存储和查询用户的浏览历史、收藏和点赞记录
 */
public class UserBehaviorUtils {

    public static final int BEHAVIOR_VIEW = 1; // 浏览行为
    public static final int BEHAVIOR_COLLECT = 2; // 收藏行为
    public static final int BEHAVIOR_LIKE = 3; // 点赞行为

    private static DatabaseHelper helper;
    private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public static void init(Context context) {
        helper = new DatabaseHelper(context, "news.db", null, 2);
    }

    /**
     * 记录用户行为
     * @param username 用户名
     * @param newsId 新闻ID
     * @param newsTitle 新闻标题
     * @param newsCategory 新闻分类
     * @param newsUrl 新闻URL
     * @param behaviorType 行为类型
     */
    public static void recordUserBehavior(String username, String newsId, String newsTitle, 
                                         String newsCategory, String newsUrl, int behaviorType) {
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(newsUrl)) {
            return;
        }

        SQLiteDatabase database = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("news_id", newsId);
        values.put("news_title", newsTitle);
        values.put("news_category", newsCategory);
        values.put("news_url", newsUrl);
        values.put("behavior_type", behaviorType);
        values.put("behavior_time", sdf.format(new Date()));

        // 插入或更新记录
        Cursor cursor = database.query("UserBehavior", null, 
                "username = ? AND news_url = ? AND behavior_type = ?", 
                new String[]{username, newsUrl, String.valueOf(behaviorType)}, 
                null, null, null);

        if (cursor.moveToFirst()) {
            // 更新现有记录
            database.update("UserBehavior", values, 
                    "username = ? AND news_url = ? AND behavior_type = ?", 
                    new String[]{username, newsUrl, String.valueOf(behaviorType)});
        } else {
            // 插入新记录
            database.insert("UserBehavior", null, values);
        }

        cursor.close();
        database.close();
    }

    /**
     * 获取用户的兴趣偏好
     * @param username 用户名
     * @return 兴趣偏好，key为分类名称，value为兴趣权重
     */
    public static Map<String, Integer> getUserInterests(String username) {
        if (TextUtils.isEmpty(username)) {
            return new HashMap<>();
        }

        SQLiteDatabase database = helper.getReadableDatabase();
        Cursor cursor = database.query("UserBehavior", 
                new String[]{"news_category", "COUNT(*) AS count"}, 
                "username = ?", new String[]{username}, 
                "news_category", null, "count DESC");

        Map<String, Integer> interests = new HashMap<>();
        while (cursor.moveToNext()) {
            String category = cursor.getString(cursor.getColumnIndex("news_category"));
            int count = cursor.getInt(cursor.getColumnIndex("count"));
            interests.put(category, count);
        }

        cursor.close();
        database.close();
        return interests;
    }

    /**
     * 获取用户最近浏览的新闻
     * @param username 用户名
     * @param limit 限制数量
     * @return 最近浏览的新闻列表
     */
    public static List<Map<String, String>> getUserRecentViews(String username, int limit) {
        if (TextUtils.isEmpty(username)) {
            return new ArrayList<>();
        }

        SQLiteDatabase database = helper.getReadableDatabase();
        Cursor cursor = database.query("UserBehavior", 
                new String[]{"news_id", "news_title", "news_category", "news_url", "behavior_time"}, 
                "username = ? AND behavior_type = ?", 
                new String[]{username, String.valueOf(BEHAVIOR_VIEW)}, 
                null, null, "behavior_time DESC", String.valueOf(limit));

        List<Map<String, String>> recentViews = new ArrayList<>();
        while (cursor.moveToNext()) {
            Map<String, String> news = new HashMap<>();
            news.put("news_id", cursor.getString(cursor.getColumnIndex("news_id")));
            news.put("news_title", cursor.getString(cursor.getColumnIndex("news_title")));
            news.put("news_category", cursor.getString(cursor.getColumnIndex("news_category")));
            news.put("news_url", cursor.getString(cursor.getColumnIndex("news_url")));
            news.put("behavior_time", cursor.getString(cursor.getColumnIndex("behavior_time")));
            recentViews.add(news);
        }

        cursor.close();
        database.close();
        return recentViews;
    }

    /**
     * 获取用户收藏的新闻
     * @param username 用户名
     * @return 收藏的新闻列表
     */
    public static List<Map<String, String>> getUserCollections(String username) {
        if (TextUtils.isEmpty(username)) {
            return new ArrayList<>();
        }

        SQLiteDatabase database = helper.getReadableDatabase();
        Cursor cursor = database.query("UserBehavior", 
                new String[]{"news_id", "news_title", "news_category", "news_url", "behavior_time"}, 
                "username = ? AND behavior_type = ?", 
                new String[]{username, String.valueOf(BEHAVIOR_COLLECT)}, 
                null, null, "behavior_time DESC");

        List<Map<String, String>> collections = new ArrayList<>();
        while (cursor.moveToNext()) {
            Map<String, String> news = new HashMap<>();
            news.put("news_id", cursor.getString(cursor.getColumnIndex("news_id")));
            news.put("news_title", cursor.getString(cursor.getColumnIndex("news_title")));
            news.put("news_category", cursor.getString(cursor.getColumnIndex("news_category")));
            news.put("news_url", cursor.getString(cursor.getColumnIndex("news_url")));
            news.put("behavior_time", cursor.getString(cursor.getColumnIndex("behavior_time")));
            collections.add(news);
        }

        cursor.close();
        database.close();
        return collections;
    }

    /**
     * 清除用户的所有行为记录
     * @param username 用户名
     */
    public static void clearUserBehavior(String username) {
        if (TextUtils.isEmpty(username)) {
            return;
        }

        SQLiteDatabase database = helper.getWritableDatabase();
        database.delete("UserBehavior", "username = ?", new String[]{username});
        database.close();
    }
}
