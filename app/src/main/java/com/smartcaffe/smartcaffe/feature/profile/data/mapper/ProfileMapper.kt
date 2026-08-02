package com.smartcaffe.smartcaffe.feature.profile.data.mapper

import com.smartcaffe.smartcaffe.feature.profile.data.dto.ProfileDto
import com.smartcaffe.smartcaffe.feature.profile.domain.model.Profile

fun ProfileDto.toDomain(): Profile = Profile(
    id = id,
    name = name,
    email = email,
    role = role,
    createdAt = createdAt
)