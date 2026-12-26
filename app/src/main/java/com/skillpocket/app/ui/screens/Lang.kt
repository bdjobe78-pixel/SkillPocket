package com.skillpocket.app.ui.screens

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object Lang {
    var bengali by mutableStateOf(false)

    private fun prefs(context: Context) =
        context.getSharedPreferences("lang", Context.MODE_PRIVATE)

    fun load(context: Context) {
        bengali = prefs(context).getBoolean("bn", false)
    }

    fun toggle(context: Context) {
        bengali = !bengali
        prefs(context).edit().putBoolean("bn", bengali).apply()
    }
}

private val Bengali = mapOf(
    "Build Your Future" to "আপনার ভবিষ্যৎ গড়ুন",
    "Create your professional CV" to "আপনার প্রফেশনাল CV বানান",
    "Create My CV  →" to "আমার CV বানান  →",
    "My Profile" to "আমার প্রোফাইল",
    "My Skills" to "আমার দক্ষতা",
    "Skills" to "দক্ষতা",
    "Experience" to "অভিজ্ঞতা",
    "Education" to "শিক্ষা",
    "Projects" to "প্রজেক্ট",
    "Certificates" to "সার্টিফিকেট",
    "Build CV" to "CV তৈরি",
    "Portfolio" to "পোর্টফোলিও",
    "← Back to Dashboard" to "← হোমে ফিরুন",
    "Full name" to "পুরো নাম",
    "Headline / Job title" to "পদবি / পেশা",
    "Email" to "ইমেইল",
    "Phone" to "ফোন",
    "Location" to "ঠিকানা",
    "Website" to "ওয়েবসাইট",
    "Summary" to "সংক্ষিপ্ত পরিচিতি",
    "Save" to "সেভ করুন",
    "Saved ✓" to "সেভ হয়েছে ✓",
    "Add\nPhoto" to "ছবি\nযোগ করুন",
    "Backup & Restore" to "ব্যাকআপ ও রিস্টোর",
    "Backup my data" to "তথ্য ব্যাকআপ করুন",
    "Restore from backup" to "ব্যাকআপ থেকে ফেরত আনুন",
    "Backup saved ✓" to "ব্যাকআপ সেভ হয়েছে ✓",
    "Restored ✓ Go back and open this page again" to "ফেরত এসেছে ✓ পেজটি আবার খুলুন",
    "Restore backup?" to "ব্যাকআপ ফেরত আনবেন?",
    "Current data in the app will be replaced." to "অ্যাপের বর্তমান তথ্য বদলে যাবে।",
    "Choose file" to "ফাইল বাছুন",
    "Cancel" to "বাতিল",
    "Skill name" to "দক্ষতার নাম",
    "Category" to "ধরন",
    "Add Skill" to "দক্ষতা যোগ করুন",
    "Update Skill" to "দক্ষতা আপডেট করুন",
    "Job title" to "পদের নাম",
    "Company" to "প্রতিষ্ঠান",
    "Period (e.g. 2023 - 2025)" to "সময়কাল (যেমন 2023 - 2025)",
    "Description" to "বিবরণ",
    "Add Experience" to "অভিজ্ঞতা যোগ করুন",
    "Update Experience" to "অভিজ্ঞতা আপডেট করুন",
    "Degree / Exam" to "ডিগ্রি / পরীক্ষা",
    "Institution" to "শিক্ষা প্রতিষ্ঠান",
    "Year (e.g. 2022)" to "সাল (যেমন 2022)",
    "Result / GPA" to "ফলাফল / GPA",
    "Add Education" to "শিক্ষা যোগ করুন",
    "Update Education" to "শিক্ষা আপডেট করুন",
    "Project title" to "প্রজেক্টের নাম",
    "Your role" to "আপনার ভূমিকা",
    "Tools / Tech used" to "ব্যবহৃত টুল / প্রযুক্তি",
    "Link" to "লিংক",
    "Highlights" to "উল্লেখযোগ্য দিক",
    "Add Project" to "প্রজেক্ট যোগ করুন",
    "Update Project" to "প্রজেক্ট আপডেট করুন",
    "Certificate title" to "সার্টিফিকেটের নাম",
    "Issued by" to "প্রদানকারী",
    "Year" to "সাল",
    "Credential ID" to "সার্টিফিকেট আইডি",
    "Add Certificate" to "সার্টিফিকেট যোগ করুন",
    "Update Certificate" to "সার্টিফিকেট আপডেট করুন",
    "Edit" to "এডিট",
    "Delete" to "মুছুন",
    "Choose a template" to "ডিজাইন বাছুন",
    "Create PDF" to "PDF তৈরি করুন",
    "PDF ready ✓" to "PDF তৈরি হয়েছে ✓",
    "Save to phone" to "ফোনে সেভ করুন",
    "Share" to "শেয়ার করুন",
    "Profile" to "পরিচিতি",
    "Work Experience" to "কর্ম অভিজ্ঞতা",
    "Signature" to "স্বাক্ষর",
)

fun tr(text: String): String = if (Lang.bengali) Bengali[text] ?: text else text
