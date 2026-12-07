package com.example.ternakku.utils

import com.example.ternakku.R
import java.util.Locale

fun getHewanImage(jenis: String): Int {

    val tipe = jenis.trim().lowercase(Locale.ROOT)

    return when {

        tipe.contains("sapi") ->
            R.drawable.hewan_sapi

        tipe.contains("kambing") ->
            R.drawable.hewan_kambing

        tipe.contains("domba") ->
            R.drawable.hewan_domba

        tipe.contains("kalkun") ->
            R.drawable.hewan_kalkun

        tipe.contains("ayam") ->
            R.drawable.hewan_ayam

        tipe.contains("bebek") ||
                tipe.contains("itik") ->
            R.drawable.hewan_bebek

        tipe.contains("kerbau") ->
            R.drawable.hewan_kerbau

        tipe.contains("kelinci") ->
            R.drawable.hewan_kelinci

        tipe.contains("kuda") ->
            R.drawable.hewan_kuda

        tipe.contains("angsa") ->
            R.drawable.hewan_angsa

        else ->
            R.drawable.hewan_default
    }
}