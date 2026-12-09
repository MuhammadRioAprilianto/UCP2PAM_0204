package com.ktp.ternakku_204.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HEWAN_LIST = "hewan_list"
    const val ARG_HEWAN_ID = "id"
    const val HEWAN_FORM_BASE = "hewan_form"
    const val HEWAN_FORM = "$HEWAN_FORM_BASE?$ARG_HEWAN_ID={$ARG_HEWAN_ID}"

    fun hewanForm(id: Int? = null): String {
        return if (id != null) {
            "$HEWAN_FORM_BASE?$ARG_HEWAN_ID=$id"
        } else {
            HEWAN_FORM_BASE
        }
    }
}
