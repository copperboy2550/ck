package com.example.ui.screens

object Trans {
    fun t(key: String, lang: String): String {
        val th = mapOf(
            "app_title" to "แอปปฏิทินและการเงินแสนสนุก",
            "calendar" to "ปฏิทิน",
            "finance" to "การเงิน",
            "log_book" to "สมุดบันทึก",
            "reports_budgets" to "รายงานและงบประมาณ",
            "ai_coach" to "โค้ช AI",
            "quick_entry" to "บันทึกด่วนรายวัน",
            "expense" to "รายจ่าย",
            "income" to "รายรับ",
            "category" to "หมวดหมู่",
            "detail_preset" to "รายละเอียดด่วน",
            "amount" to "จำนวนเงิน (บาท)",
            "notes" to "บันทึกเพิ่มเติม",
            "add_record" to "เพิ่มบันทึก",
            "recent_transactions" to "ธุรกรรมล่าสุด",
            "no_transactions" to "ยังไม่มีการบันทึกธุรกรรม",
            "limit_set" to "ตั้งงบประมาณ",
            "category_budgets" to "งบประมาณตามหมวดหมู่",
            "no_limits" to "ยังไม่ได้ตั้งงบประมาณรายหมวดหมู่",
            "set_limit_desc" to "ตั้งค่าขีดจำกัดสำหรับแต่ละหมวดหมู่เพื่อควบคุมรายจ่าย",
            "net_balance" to "ยอดเงินคงเหลือสุทธิ",
            "total_income" to "รายรับรวมรอบช่วงเวลา",
            "total_expenses" to "รายจ่ายรวมรอบช่วงเวลา",
            "spent" to "จ่ายแล้ว",
            "limit" to "งบประมาณ",
            "remaining" to "คงเหลือ",
            "over_limit" to "เกินงบแล้ว! ⚠️",
            "within_limit" to "อยู่ในงบประมาณ",
            "goal_achieved" to "สำเร็จเป้าหมาย! 🎉",
            "keep_going" to "สู้ต่อไปเพื่อเป้าหมาย",
            "remy_title" to "ร้านอาหารงบประมาณของเรมี (Remy's Bistro)",
            "remy_quote" to "\"ใครๆ ก็คุมงบได้... เหมือนกับที่ใครๆ ก็ทำอาหารได้! มาเตรียมสูตรอาหารทางการเงินและคุมงบประมาณของคุณกันครับ!\"",
            "timeframe" to "ช่วงเวลาการวิเคราะห์",
            "monthly" to "รายเดือน (30 วันล่าสุด)",
            "yearly" to "รายปี (365 วันล่าสุด)",
            "populate_demo" to "สร้างข้อมูลจำลองเพื่อคุมงบด่วน 🎬",
            "add_event" to "เพิ่มกิจกรรม / การแจ้งเตือน",
            "title" to "หัวข้อกิจกรรม",
            "description" to "คำอธิบายเพิ่มเติม (ไม่บังคับ)",
            "time_slot" to "ช่วงเวลา",
            "save" to "บันทึก",
            "cancel" to "ยกเลิก",
            "all_day" to "ทั้งวัน",
            "task_switch" to "งานที่ต้องทำ (มีช่องติ๊กการสำเร็จ)",
            "event_switch" to "กิจกรรมปฏิทิน (นัดหมายทั่วไป)",
            "no_events" to "ไม่มีกิจกรรมหรือการแจ้งเตือนในวันนี้",
            "tap_plus" to "แตะปุ่ม + ด้านล่างเพื่อเพิ่มกิจกรรมด่วน",
            "pending_reminders" to "คุณยังมีงานค้างอยู่ %s งาน",
            "delete" to "ลบ",
            "add_limit" to "กำหนดวงเงิน",
            "set_budget_title" to "ตั้งค่าวงเงินงบประมาณ",
            "limit_amount" to "จำนวนวงเงิน (บาท)",
            "save_limit" to "บันทึกวงเงิน",
            "period_totals" to "สรุปผลรวมตามช่วงเวลา",
            "no_income_warning" to "ยังไม่มีรายรับในรอบนี้! ลองเพิ่มรายรับหรือกดปุ่มด้านล่างเพื่อจำลองข้อมูลเล่นดูได้ครับ",
            "budget_recipe" to "สูตรสำเร็จสัดส่วนคุมงบสำหรับคุณ (สูตร 50/30/20)",
            "savings_goals" to "เงินออมและเป้าหมาย",
            "investing" to "การลงทุน",
            "mortgage_loans" to "เงินกู้และหนี้สิน",
            "bills_utilities" to "บิลและสาธารณูปโภค"
        )

        val en = mapOf(
            "app_title" to "Calendar & Finance Happy Tracker",
            "calendar" to "Calendar",
            "finance" to "Finance",
            "log_book" to "Log Book",
            "reports_budgets" to "Reports & Budgets",
            "ai_coach" to "AI Coach",
            "quick_entry" to "Quick Daily Entry",
            "expense" to "Expense",
            "income" to "Income",
            "category" to "Category",
            "detail_preset" to "Quick Details",
            "amount" to "Amount (฿)",
            "notes" to "Optional Notes",
            "add_record" to "Add Record",
            "recent_transactions" to "Recent Transactions",
            "no_transactions" to "No transactions logged yet",
            "limit_set" to "Set Limit",
            "category_budgets" to "Category Budgets & Limits",
            "no_limits" to "No budget limits set yet",
            "set_limit_desc" to "Set limit for a category to track spending limits.",
            "net_balance" to "Net Balance",
            "total_income" to "Total Period Income",
            "total_expenses" to "Total Period Expenses",
            "spent" to "Spent",
            "limit" to "Limit",
            "remaining" to "Remaining",
            "over_limit" to "Over Limit! ⚠️",
            "within_limit" to "Within Limit",
            "goal_achieved" to "Goal Achieved! 🎉",
            "keep_going" to "Keep Going",
            "remy_title" to "Remy's Budget Bistro",
            "remy_quote" to "\"Anyone can cook... and anyone can budget! Let's prep your monthly and yearly recipe for financial success!\"",
            "timeframe" to "Analysis Timeframe",
            "monthly" to "Monthly (Last 30 Days)",
            "yearly" to "Yearly (Last 365 Days)",
            "populate_demo" to "Populate Pixar Demo Budget 🎬",
            "add_event" to "Add Event or Reminder",
            "title" to "Title",
            "description" to "Description (Optional)",
            "time_slot" to "Time Slot",
            "save" to "Save",
            "cancel" to "Cancel",
            "all_day" to "All Day",
            "task_switch" to "Task (With Checkbox Reminder)",
            "event_switch" to "Event (Calendar Appointment)",
            "no_events" to "No events or reminders today",
            "tap_plus" to "Tap + to add an event or reminder",
            "pending_reminders" to "You have %s pending tasks",
            "delete" to "Delete",
            "add_limit" to "Set Limit",
            "set_budget_title" to "Set Budget Limit",
            "limit_amount" to "Limit Amount (฿)",
            "save_limit" to "Save Limit",
            "period_totals" to "Period Totals Overview",
            "no_income_warning" to "No income recorded for this period yet! Add some transactions or click below to simulate sandbox data.",
            "budget_recipe" to "Your Interactive Budget Allocation (50/30/20 Recipe)",
            "savings_goals" to "Savings & Goals",
            "investing" to "Investing",
            "mortgage_loans" to "Mortgage & Loans",
            "bills_utilities" to "Bills & Utilities"
        )

        return if (lang == "TH") th[key] ?: (en[key] ?: key) else en[key] ?: key
    }

    // Localized category translation helper
    fun cat(category: String, lang: String): String {
        if (lang != "TH") return category
        return when (category) {
            "Food & Dining" -> "อาหารและเครื่องดื่ม"
            "Transport" -> "การเดินทาง"
            "Bills & Utilities" -> "บิลและสาธารณูปโภค"
            "Mortgage & Loans" -> "เงินกู้และหนี้สิน"
            "Investing" -> "การลงทุน"
            "Savings & Goals" -> "เงินออมและเป้าหมาย"
            "Shopping" -> "ช็อปปิ้ง"
            "Entertainment" -> "ความบันเทิง"
            "Health & Fitness" -> "สุขภาพและฟิตเนส"
            "Education" -> "การศึกษา"
            "Other Expense" -> "ค่าใช้จ่ายอื่นๆ"
            "Salary" -> "เงินเดือน"
            "Freelance & Gigs" -> "งานอิสระและพาร์ทไทม์"
            "Investments" -> "ผลตอบแทนจากการลงทุน"
            "Savings Withdrawal" -> "ถอนเงินออม"
            "Other Income" -> "รายได้อื่นๆ"
            else -> category
        }
    }
}
