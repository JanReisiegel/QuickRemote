package com.reisiegel.quickremote.models

import com.reisiegel.quickremote.R

enum class AppDestination(val route: String, val label: String, val icon: Int) {
    Favourites("favourites", "Favourites", R.drawable.ic_favourites),
    SearchRemote("add_remote", "Search Remote", R.drawable.ic_search),
    ReadNFC("read_nfc", "NFC Remote", R.drawable.ic_nfc)
}