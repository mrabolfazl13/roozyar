# اسکیمای دیتابیس

فایل: `roozkav.db` — پیاده‌سازی: `SQLiteOpenHelper` — نسخه: ۱.

## جدول‌ها

### tasks
`id` INTEGER PK AUTOINCREMENT، `title` TEXT NOT NULL، `notes` TEXT، `dueDate` INTEGER (epochDay)، `dueTime` TEXT (HH:mm)، `priority` TEXT، `category` TEXT، `completed` INTEGER، `completedAt` INTEGER، `createdAt` INTEGER، `sortOrder` INTEGER، `goalId` INTEGER.

### habits
`id` INTEGER PK، `title` TEXT، `note` TEXT، `emoji` TEXT، `color` TEXT، `targetPerWeek` INTEGER، `createdAt` INTEGER، `archived` INTEGER، `sortOrder` INTEGER.

### habit_logs
`habitId` INTEGER، `epochDay` INTEGER؛ کلید اصلی مرکب `(habitId, epochDay)`.

### goals
`id` INTEGER PK، `title` TEXT، `description` TEXT، `targetDate` INTEGER، `color` TEXT، `category` TEXT، `createdAt` INTEGER، `archived` INTEGER، `sortOrder` INTEGER.

### milestones
`id` INTEGER PK، `goalId` INTEGER، `title` TEXT، `done` INTEGER، `sortOrder` INTEGER.

### notes
`id` INTEGER PK، `title` TEXT، `content` TEXT، `color` TEXT، `pinned` INTEGER، `tag` TEXT، `createdAt` INTEGER، `updatedAt` INTEGER.

### focus_sessions
`id` INTEGER PK، `startedAt` INTEGER (epoch millis)، `minutes` INTEGER، `completed` INTEGER، `label` TEXT.

## ایندکس‌ها

- `idx_tasks_due` روی `tasks(dueDate)`
- `idx_habit_logs_day` روی `habit_logs(epochDay)`
- `idx_milestones_goal` روی `milestones(goalId)`

## محدودیت‌ها و سیاست مهاجرت

- Foreign Key تعریف نشده است؛ یکپارچگی در Repository مدیریت می‌شود.
- نسخه ۱ است و `onUpgrade` خالی است. هر تغییر بعدی باید نسخه را افزایش دهد و مهاجرت صریح بنویسد.
- پشتیبان JSON همه هفت جدول را پوشش می‌دهد و بازیابی در یک تراکنش انجام می‌شود.
- تاریخ‌ها به‌صورت epochDay (شمسی محاسبه‌شده) ذخیره می‌شوند؛ `startedAt` تمرکز میلی‌ثانیه است.
