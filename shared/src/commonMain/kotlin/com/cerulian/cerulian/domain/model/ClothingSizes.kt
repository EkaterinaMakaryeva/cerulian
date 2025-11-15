package com.cerulian.cerulian.domain.model

import kotlinx.serialization.Serializable

/**
 * Domain model representing clothing sizes across different standards
 */
@Serializable
data class ClothingSizes(
    val sizeUS: String? = null,
    val sizeUK: String? = null,
    val sizeEU: String? = null,
    val shoeSize: String? = null,
    val ringSize: String? = null,
    val underwearSize: String? = null
) {
    fun hasAnySize(): Boolean =
        !sizeUS.isNullOrBlank() ||
        !sizeUK.isNullOrBlank() ||
        !sizeEU.isNullOrBlank() ||
        !shoeSize.isNullOrBlank() ||
        !ringSize.isNullOrBlank() ||
        !underwearSize.isNullOrBlank()
}
