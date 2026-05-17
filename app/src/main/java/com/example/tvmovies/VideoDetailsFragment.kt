package com.example.tvmovies

import android.os.Bundle
import androidx.leanback.app.DetailsSupportFragment
import androidx.leanback.widget.*
import coil.load
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import coil.imageLoader
import coil.request.ImageRequest

class VideoDetailsFragment : DetailsSupportFragment() {

    private lateinit var mSelectedMovie: Movie
    private lateinit var mDetailsBackend: FullWidthDetailsOverviewRowPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mSelectedMovie = requireActivity().intent.getSerializableExtra(DetailsActivity.MOVIE) as Movie
        setupPresenter()
        setupDetailsOverviewRow()
    }

    private fun setupPresenter() {
        mDetailsBackend = FullWidthDetailsOverviewRowPresenter(DetailsDescriptionPresenter())
        val ps = ClassPresenterSelector().apply {
            addClassPresenter(DetailsOverviewRow::class.java, mDetailsBackend)
            addClassPresenter(ListRow::class.java, ListRowPresenter())
        }
        adapter = ArrayObjectAdapter(ps)
    }

    private fun setupDetailsOverviewRow() {
        val row = DetailsOverviewRow(mSelectedMovie)
        
        val request = ImageRequest.Builder(requireContext())
            .data(mSelectedMovie.cardImageUrl)
            .target { result ->
                row.imageDrawable = result
                adapter.notifyItemRangeChanged(0, 1)
            }
            .build()
        requireContext().imageLoader.enqueue(request)

        (adapter as ArrayObjectAdapter).add(row)
    }
}
