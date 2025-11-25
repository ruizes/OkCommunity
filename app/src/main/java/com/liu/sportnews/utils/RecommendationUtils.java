package com.liu.sportnews.utils;

import com.liu.sportnews.bean.NewsBean.NewsDetailList;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * 新闻推荐算法工具类
 * 基于用户浏览历史、收藏及点赞记录，分析兴趣偏好，精准推送相关新闻
 */
public class RecommendationUtils {

    // 兴趣标签权重
    private static final int WEIGHT_BROWSE = 1;
    private static final int WEIGHT_COLLECT = 5;
    private static final int WEIGHT_LIKE = 3;

    // 用户兴趣标签
    private static Map<String, Integer> userInterests = new HashMap<>();

    // 新闻分类映射
    private static Map<String, String> newsCategoryMap = new HashMap<>();

    static {
        // 初始化新闻分类映射
        newsCategoryMap.put("top", "头条");
        newsCategoryMap.put("shehui", "社会");
        newsCategoryMap.put("guonei", "国内");
        newsCategoryMap.put("guoji", "国际");
        newsCategoryMap.put("yule", "娱乐");
        newsCategoryMap.put("tiyu", "体育");
        newsCategoryMap.put("junshi", "军事");
        newsCategoryMap.put("keji", "科技");
        newsCategoryMap.put("caijing", "财经");
        newsCategoryMap.put("shishang", "时尚");
    }

    /**
     * 更新用户兴趣标签
     * @param category 新闻分类
     * @param actionType 操作类型：browse, collect, like
     */
    public static void updateUserInterest(String category, String actionType) {
        if (category == null || actionType == null) {
            return;
        }

        int weight = 0;
        switch (actionType) {
            case "browse":
                weight = WEIGHT_BROWSE;
                break;
            case "collect":
                weight = WEIGHT_COLLECT;
                break;
            case "like":
                weight = WEIGHT_LIKE;
                break;
        }

        if (weight > 0) {
            userInterests.put(category, userInterests.getOrDefault(category, 0) + weight);
        }
    }

    /**
     * 推荐新闻
     * @param newsList 待推荐的新闻列表
     * @param count 推荐数量
     * @return 推荐的新闻列表
     */
    public static List<NewsDetailList> recommendNews(List<NewsDetailList> newsList, int count) {
        if (newsList == null || newsList.isEmpty()) {
            return new ArrayList<>();
        }

        // 计算每个新闻的推荐分数
        PriorityQueue<NewsScore> priorityQueue = new PriorityQueue<>((a, b) -> b.score - a.score);

        for (NewsDetailList news : newsList) {
            int score = calculateNewsScore(news);
            priorityQueue.offer(new NewsScore(news, score));
        }

        // 取出前count个新闻
        List<NewsDetailList> recommendedList = new ArrayList<>();
        int i = 0;
        while (!priorityQueue.isEmpty() && i < count) {
            recommendedList.add(priorityQueue.poll().news);
            i++;
        }

        return recommendedList;
    }

    /**
     * 计算新闻的推荐分数
     * @param news 新闻
     * @return 推荐分数
     */
    private static int calculateNewsScore(NewsDetailList news) {
        if (news == null) {
            return 0;
        }

        // 默认分数
        int score = 10;

        // 根据新闻分类计算兴趣分数
        String category = getNewsCategory(news);
        if (category != null) {
            score += userInterests.getOrDefault(category, 0);
        }

        // 根据新闻发布时间调整分数（越新分数越高）
        score += calculateTimeScore(news.date);

        return score;
    }

    /**
     * 获取新闻分类
     * @param news 新闻
     * @return 新闻分类
     */
    private static String getNewsCategory(NewsDetailList news) {
        if (news == null) {
            return null;
        }

        // 这里可以根据新闻的url、title等信息判断分类
        // 暂时返回默认分类
        return "top";
    }

    /**
     * 计算时间分数
     * @param date 新闻发布时间
     * @return 时间分数
     */
    private static int calculateTimeScore(String date) {
        if (date == null) {
            return 0;
        }

        // 简单实现：假设日期格式为"yyyy-MM-dd HH:mm"
        // 越新的新闻分数越高，最多加10分
        try {
            String[] parts = date.split(" ");
            if (parts.length == 2) {
                String[] dateParts = parts[0].split("-");
                String[] timeParts = parts[1].split(":");

                int year = Integer.parseInt(dateParts[0]);
                int month = Integer.parseInt(dateParts[1]);
                int day = Integer.parseInt(dateParts[2]);

                // 假设当前是2023年，计算新闻发布距离现在的天数
                int currentYear = 2023;
                int currentMonth = 1;
                int currentDay = 1;

                int days = (currentYear - year) * 365 + (currentMonth - month) * 30 + (currentDay - day);

                // 最多加10分，每天减1分
                return Math.max(0, 10 - days);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    /**
     * 新闻分数类
     */
    private static class NewsScore {
        private NewsDetailList news;
        private int score;

        public NewsScore(NewsDetailList news, int score) {
            this.news = news;
            this.score = score;
        }
    }
}
