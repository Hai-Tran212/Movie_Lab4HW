package com.example.tvmovies

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.leanback.app.BrowseSupportFragment
import androidx.leanback.widget.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainFragment : BrowseSupportFragment() {

    private val TAG = "MainFragment"
    private val mRowsAdapter = ArrayObjectAdapter(ListRowPresenter())
    
    private val apiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.themoviedb.org/3/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TMDBApiService::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupUI()
        loadData()
        setupEventListeners()
    }

    private fun setupUI() {
        title = "TMDB Movies"
        headersState = HEADERS_ENABLED
        isHeadersTransitionOnBackEnabled = true
        adapter = mRowsAdapter
    }

    private fun loadData() {

            // 1. Giữ nguyên 2 dòng gọi dữ liệu từ API TMDB như bạn đã làm
            fetchMovies("Trending", apiService.getPopularMovies(BuildConfig.TMDB_API_KEY))
            fetchMovies("Top Rated", apiService.getTopRatedMovies(BuildConfig.TMDB_API_KEY))

            // 2. THÊM ĐOẠN MỒI NÀY VÀO: Tạo một hàng trống tạm thời để giữ UI không bị sập
            val dummyHeader = HeaderItem(0, "Loading Movies...")
            val dummyAdapter = ArrayObjectAdapter(CardPresenter())
            // Thêm một đối tượng rỗng hoặc tiêu đề mồi vào để Leanback có cái để vẽ ban đầu
            mRowsAdapter.add(ListRow(dummyHeader, dummyAdapter))
    }

    private fun addLocalMovies() {
        val category = "Local Samples"
        val movies = MovieList.list
        val listRowAdapter = ArrayObjectAdapter(CardPresenter())
        listRowAdapter.addAll(0, movies)
        val header = HeaderItem(mRowsAdapter.size().toLong(), category)
        mRowsAdapter.add(ListRow(header, listRowAdapter))
    }

    private fun fetchMovies(category: String, call: Call<TMDBResponse>) {
        call.enqueue(object : Callback<TMDBResponse> {
            override fun onResponse(call: Call<TMDBResponse>, response: Response<TMDBResponse>) {
                if (response.isSuccessful) {
                    val movies = response.body()?.results?.map { it.toMovie() } ?: emptyList()
                    if (movies.isNotEmpty()) {
                        val listRowAdapter = ArrayObjectAdapter(CardPresenter())
                        listRowAdapter.addAll(0, movies)
                        val header = HeaderItem(mRowsAdapter.size().toLong(), category)
                        mRowsAdapter.add(ListRow(header, listRowAdapter))
                        Log.d(TAG, "Added category: $category")
                    }
                } else {
                    Log.e(TAG, "API Error ($category): ${response.code()}")
                }
            }

            override fun onFailure(call: Call<TMDBResponse>, t: Throwable) {
                Log.e(TAG, "Network Failure ($category): ${t.message}")
            }
        })
    }

    private fun setupEventListeners() {
        onItemViewClickedListener = OnItemViewClickedListener { _, item, _, _ ->
            if (item is Movie) {
                val intent = Intent(requireActivity(), DetailsActivity::class.java)
                intent.putExtra(DetailsActivity.MOVIE, item)
                startActivity(intent)
            }
        }
    }
}
