package com.jimenezgarciaca.recipes4android.ui.view

import com.jimenezgarciaca.recipes4android.AppViewModel

class ViewParameters(
    val vm: AppViewModel,
    val back: (() -> Unit)?
)