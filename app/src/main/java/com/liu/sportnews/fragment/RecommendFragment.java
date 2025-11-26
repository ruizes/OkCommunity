package com.liu.sportnews.fragment;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.widget.SwipeRefreshLayout;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.gson.Gson;
import com.liu.sportnews.NewsDetailActivity;
import com.liu.sportnews.R;
import com.liu.sportnews.adapter.RVAdapter;
import com.liu.sportnews.bean.NewsBean;
import com.liu.sportnews.bean.NewsBean.NewsDetailList;
import com.liu.sportnews.utils.CacheUtils;
import com.liu.sportnews.utils.Config;
import com.liu.sportnews.utils.ConnectionUtils;
import com.liu.sportnews.utils.UserBehaviorUtils;
import com.orhanobut.logger.Logger;
import com.zhy.http.okhttp.OkHttpUtils;
import com.zhy.http.okhttp.callback.StringCallback;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.Call;

/**
 * 推荐新闻Fragment，根据用户兴趣偏好推荐相关新闻
 */
public class RecommendFragment extends Fragment {

    private static Context mContext;

    private RVAdapter adapter;

    //总的新闻条数
    private List<NewsDetailList> mRecommendList = null;

    private List<NewsDetailList> mTopList = new ArrayList<>();
    private List<NewsDetailList> mItemList = new ArrayList<>();

    public static RecommendFragment newInstance(Context context) {
        RecommendFragment recommendFragment = new RecommendFragment();
        mContext = context;
        Logger.d("RecommendFragment");
        return recommendFragment;
    }

    private RecyclerView mRecyclerView;
    private SwipeRefreshLayout mRefreshLayout;
    private LinearLayoutManager mManager;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Logger.init("RecommendFragment");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.main_news_layout, container, false);
        //获得RecycleView
        mRecyclerView = (RecyclerView) v.findViewById(R.id.recycleView);
        mManager = new LinearLayoutManager(mContext);

        //获取RefreshLayout
        mRefreshLayout = (SwipeRefreshLayout) v.findViewById(R.id.swipeRefresh);

        return v;

    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        //RefreshLayout的设置
        mRefreshLayout.setColorSchemeResources(R.color.colorYellow);
        mRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getDataFromServer();
            }
        });

        getDataFromServer();
    }

    //根据用户浏览历史和收藏点赞记录获取推荐新闻
    private void getDataFromServer() {
        // 获取用户最近浏览的新闻
        List<UserBehaviorUtils.UserBehavior> recentHistory = UserBehaviorUtils.getRecentHistory(Config.login_name, 10);
        // 获取用户收藏的新闻
        List<UserBehaviorUtils.UserBehavior> favorites = UserBehaviorUtils.getFavorites(Config.login_name);
        
        // 分析用户兴趣，获取推荐分类
        String category = analyzeUserInterests(recentHistory, favorites);
        
        // 根据分类获取新闻数据
        String url = Config.REQUEST_URL + category + Config.KEY + Config.APP_KEY;
        String cache = CacheUtils.getCache(mContext, url);

        if (!TextUtils.isEmpty(cache)) {
            parseData(cache);
        }

        OkHttpUtils.get()
                .url(url)
                .build()
                .execute(new StringCallback() {
                    @Override
                    public void onError(Call call, Exception e, int id) {
                        Toast.makeText(mContext, "网络异常", Toast.LENGTH_SHORT).show();
                        mRefreshLayout.setRefreshing(false);
                    }

                    @Override
                    public void onResponse(String response, int id) {
                        CacheUtils.setCache(mContext, url, response);
                        if(!TextUtils.isEmpty(response)){
                            parseData(response);
                        }
                    }
                });
    }
    
    // 分析用户兴趣，获取推荐分类
    private String analyzeUserInterests(List<UserBehaviorUtils.UserBehavior> recentHistory, List<UserBehaviorUtils.UserBehavior> favorites) {
        // 统计用户浏览和收藏的新闻分类
        Map<String, Integer> categoryCount = new HashMap<>();
        
        // 统计最近浏览的新闻分类
        for (UserBehaviorUtils.UserBehavior behavior : recentHistory) {
            String category = behavior.getNewsCategory();
            if (categoryCount.containsKey(category)) {
                categoryCount.put(category, categoryCount.get(category) + 1);
            } else {
                categoryCount.put(category, 1);
            }
        }
        
        // 统计收藏的新闻分类（权重更高）
        for (UserBehaviorUtils.UserBehavior behavior : favorites) {
            String category = behavior.getNewsCategory();
            if (categoryCount.containsKey(category)) {
                categoryCount.put(category, categoryCount.get(category) + 3); // 收藏的权重是浏览的3倍
            } else {
                categoryCount.put(category, 3);
            }
        }
        
        // 选择权重最高的分类
        String maxCategory = Config.TOP; // 默认推荐头条新闻
        int maxCount = 0;
        for (Map.Entry<String, Integer> entry : categoryCount.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                maxCategory = entry.getKey();
            }
        }
        
        return maxCategory;
    }

    public void parseData(String result) {
        mRefreshLayout.setRefreshing(false);
        if (result.equals(Config.FAIL)) {
            Toast.makeText(mContext, "网络异常", Toast.LENGTH_SHORT).show();
        } else {
            Gson gson = new Gson();
            NewsBean newsBean = gson.fromJson(result, NewsBean.class);
            if (newsBean.result != null) {
                mRecommendList = newsBean.result.data;
                mTopList = mRecommendList.subList(0, 5);
                mItemList = mRecommendList.subList(5, mRecommendList.size());

                adapter = new RVAdapter(mContext, mRecommendList, mTopList, mItemList);
                mManager.setOrientation(LinearLayoutManager.VERTICAL);
                mRecyclerView.setLayoutManager(mManager);
                mRecyclerView.setAdapter(adapter);
            }
        }

        if (adapter != null) {
            adapter.setOnItemClickListener(new RVAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(View view, NewsDetailList itemData) {
                    Intent intent = new Intent(getActivity(), NewsDetailActivity.class);
                    intent.putExtra(Config.NEWS_DATA, itemData);
                    startActivity(intent);
                }
            });
        }

    }

}
