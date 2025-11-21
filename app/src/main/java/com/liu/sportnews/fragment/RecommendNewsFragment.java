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
import com.liu.sportnews.utils.Config;
import com.liu.sportnews.utils.NewsRecommendationUtils;
import com.orhanobut.logger.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * 推荐新闻Fragment，用于展示基于用户兴趣的推荐新闻
 */
public class RecommendNewsFragment extends Fragment implements NewsRecommendationUtils.RecommendationCallback {

    private static Context mContext;
    private RecyclerView mRecyclerView;
    private SwipeRefreshLayout mRefreshLayout;
    private LinearLayoutManager mLayoutManager;
    private RVAdapter mAdapter;
    private List<NewsDetailList> mRecommendNewsList = new ArrayList<>();
    private List<NewsDetailList> mTopList = new ArrayList<>();
    private List<NewsDetailList> mItemList = new ArrayList<>();

    public static RecommendNewsFragment newInstance(Context context) {
        RecommendNewsFragment fragment = new RecommendNewsFragment();
        mContext = context;
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Logger.init("RecommendNewsFragment");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.main_news_layout, container, false);
        mRecyclerView = (RecyclerView) view.findViewById(R.id.recycleView);
        mRefreshLayout = (SwipeRefreshLayout) view.findViewById(R.id.swipeRefresh);
        return view;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        initRefreshLayout();
        getRecommendNews();
    }

    /**
     * 初始化下拉刷新布局
     */
    private void initRefreshLayout() {
        mRefreshLayout.setColorSchemeResources(R.color.colorYellow);
        mRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                getRecommendNews();
            }
        });
    }

    /**
     * 获取推荐新闻
     */
    private void getRecommendNews() {
        mRefreshLayout.setRefreshing(true);
        NewsRecommendationUtils.getPersonalizedRecommendations(mContext, this);
    }

    /**
     * 处理推荐新闻结果
     * @param newsList 推荐新闻列表
     */
    @Override
    public void onRecommendationSuccess(List<NewsDetailList> newsList) {
        mRefreshLayout.setRefreshing(false);
        if (newsList != null && !newsList.isEmpty()) {
            mRecommendNewsList = newsList;
            // 分离顶部新闻和普通新闻
            if (mRecommendNewsList.size() >= 5) {
                mTopList = mRecommendNewsList.subList(0, 5);
                mItemList = mRecommendNewsList.subList(5, mRecommendNewsList.size());
            } else {
                mTopList = mRecommendNewsList;
                mItemList = new ArrayList<>();
            }
            initRecyclerView();
        } else {
            Toast.makeText(mContext, "暂无推荐新闻", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 初始化RecyclerView
     */
    private void initRecyclerView() {
        mLayoutManager = new LinearLayoutManager(mContext);
        mAdapter = new RVAdapter(mContext, mRecommendNewsList, mTopList, mItemList);
        mRecyclerView.setLayoutManager(mLayoutManager);
        mRecyclerView.setAdapter(mAdapter);

        mAdapter.setOnItemClickListener(new RVAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(View view, NewsDetailList itemData) {
                Intent intent = new Intent(getActivity(), NewsDetailActivity.class);
                intent.putExtra(Config.NEWS_DATA, itemData);
                startActivity(intent);
            }
        });
    }

    /**
     * 处理推荐失败
     * @param errorMessage 错误信息
     */
    @Override
    public void onRecommendationFailure(String errorMessage) {
        mRefreshLayout.setRefreshing(false);
        Toast.makeText(mContext, errorMessage, Toast.LENGTH_SHORT).show();
        // 获取热门新闻作为备选
        NewsRecommendationUtils.getHotNewsRecommendations(mContext, this);
    }
}
