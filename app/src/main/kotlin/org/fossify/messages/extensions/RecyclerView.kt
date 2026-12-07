package org.fossify.messages.extensions

import androidx.recyclerview.widget.RecyclerView
import com.qtalk.recyclerviewfastscroller.RecyclerViewFastScroller

fun RecyclerViewFastScroller.ensureRecyclerViewAttached(recyclerView: RecyclerView) {
    try {
        detachFastScrollerFromRecyclerView()
    } catch (_: UninitializedPropertyAccessException) {
        // XML auto-attachment may not have initialized the RecyclerView yet.
    }

    attachFastScrollerToRecyclerView(recyclerView)
}

fun RecyclerView.onScroll(
    onScrolled: ((dx: Int, dy: Int) -> Unit),
    onScrollStateChanged: ((newState: Int) -> Unit)
) {
    addOnScrollListener(object : RecyclerView.OnScrollListener() {
        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            onScrolled.invoke(dx, dy)
        }

        override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
            onScrollStateChanged.invoke(newState)
        }
    })
}
