# Chef AI - Android Studio Project

Ứng dụng nấu ăn thông minh với AI, hẹn giờ, voice input và lưu trữ công thức.

## Cấu trúc thư mục

```
app/src/main/
├── AndroidManifest.xml
├── java/com/chefai/app/
│   ├── activity/
│   │   ├── MainActivity.java         -- Màn hình chính với Bottom Navigation
│   │   ├── RecipeDetailActivity.java -- Chi tiết công thức + hẹn giờ
│   │   └── AiRecipeActivity.java     -- AI tạo công thức + voice input
│   ├── fragment/
│   │   ├── HomeFragment.java         -- Danh sách công thức + tìm kiếm
│   │   ├── FavoritesFragment.java    -- Công thức yêu thích
│   │   └── TimerFragment.java        -- Quản lý hẹn giờ
│   ├── adapter/
│   │   ├── RecipeAdapter.java        -- RecyclerView adapter cho công thức
│   │   └── TimerAdapter.java         -- RecyclerView adapter cho timer
│   ├── model/
│   │   ├── Recipe.java               -- Model công thức
│   │   └── CookingTimer.java         -- Model hẹn giờ
│   └── database/
│       └── DatabaseHelper.java       -- SQLite database helper
└── res/
    ├── layout/
    │   ├── activity_main.xml         -- Layout chính với Bottom Nav
    │   ├── fragment_home.xml         -- Layout màn hình trang chủ
    │   ├── activity_recipe_detail.xml -- Layout chi tiết công thức
    │   ├── activity_ai_recipe.xml    -- Layout AI recipe
    │   ├── fragment_timer.xml        -- Layout hẹn giờ
    │   ├── item_recipe_card.xml      -- Item card công thức
    │   └── item_timer_card.xml       -- Item card timer
    ├── menu/
    │   └── bottom_nav_menu.xml       -- Menu bottom navigation
    └── values/
        ├── colors.xml                -- Màu sắc ứng dụng
        ├── strings.xml               -- Chuỗi văn bản
        ├── styles.xml                -- Themes và styles
        └── dimens.xml                -- Kích thước
```

## Cài đặt trong Android Studio

1. Mở Android Studio
2. Chọn **Open** > chọn thư mục `android-source`
3. Đợi Gradle sync xong
4. Kết nối thiết bị Android hoặc tạo emulator
5. Bấm **Run**

## Backend AI (khuyến nghị)

Ứng dụng đã hỗ trợ gọi backend để giữ `GEMINI_API_KEY` an toàn ở server.

### 1) Chạy backend

```bash
cd backend
cp .env.example .env
# sửa GEMINI_API_KEY trong .env
npm install
npm run dev
```

Backend mặc định chạy tại `http://localhost:3000` và có endpoint:

- `POST /ai/recipes`
- `GET /health`

### 2) Cấu hình endpoint trong app

Mở app > tab **Cài đặt** > mục **AI**:

- Bật/tắt `AI offline` theo nhu cầu.
- Nhập `API endpoint backend AI`, ví dụ:
    - Emulator Android Studio: `http://10.0.2.2:3000/ai/recipes`
    - Thiết bị thật cùng Wi-Fi: `http://<IP_PC_CUA_BAN>:3000/ai/recipes`

## Tính năng

- **AI Recipe** — Nhập nguyên liệu, AI tạo nhiều công thức theo JSON schema DB
- **Voice Input** — Nói tên nguyên liệu bằng giọng nói
- **Hẹn giờ** — Nhiều timer cùng lúc, quick-start presets
- **Lưu trữ** — SQLite database, công thức mẫu có sẵn
- **Yêu thích** — Đánh dấu và lọc công thức yêu thích
- **Tìm kiếm & lọc** — Tìm theo tên và danh mục

## Dependencies (build.gradle)

- Material Design 3
- RecyclerView, CardView
- FlexboxLayout (cho chip ingredients)
- AndroidX AppCompat, Fragment, Coordinator Layout
