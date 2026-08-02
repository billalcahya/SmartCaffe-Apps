package com.smartcaffe.smartcaffe.feature.user.data.mapper

import com.smartcaffe.smartcaffe.feature.user.data.dto.UserDto
import com.smartcaffe.smartcaffe.feature.user.domain.model.User

fun UserDto.toDomain(): User = User(
    id = id,
    name = name,
    email = email,
    role = role,
    isActive = isActive,
    createdAt = createdAt
)