package com.example.internshipapp.data

// 本地演示账号，后面接 FastAPI 后会替换成真正的后端登录
val demoUsers = listOf(
    User(
        username = "student01",
        password = "123456",
        role = Role.STUDENT,
        displayName = "学生甲"
    ),
    User(
        username = "teacher01",
        password = "123456",
        role = Role.TEACHER,
        displayName = "王老师"
    )
)