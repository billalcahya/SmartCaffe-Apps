package com.smartcaffe.smartcaffe.feature.auth.data.mapper

import com.smartcaffe.smartcaffe.feature.auth.data.dto.UserDto
import com.smartcaffe.smartcaffe.feature.auth.domain.model.User

fun UserDto.toDomain(): User = User(
    id = id,
    name = name,
    email = email,
    role = role,
    imageUrl = imageUrl,
    isActive = isActive
)

fun User.toDto(): UserDto = UserDto(
    id = id,
    name = name,
    email = email,
    role = role,
    imageUrl = imageUrl,
    isActive = isActive
)