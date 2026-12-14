package com.lutfi.nusantaraai

data class ModelLagu(
    val judul: String,
    val link: String,
    val tipe: String,
    /** Identitas stabil (mis. drive:<id>) supaya lagu yang sama tidak dobel
     *  walaupun link-nya berubah bentuk. Kosong untuk data lama. */
    val id: String = ""
)
