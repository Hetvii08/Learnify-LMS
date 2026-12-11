package com.hetvi.learnify

import android.app.*
import android.os.Bundle
import android.content.*
import android.database.sqlite.*
import android.graphics.Color
import android.widget.*

class Store(context: Context): SQLiteOpenHelper(context,"learnify.db",null,1) {
 override fun onCreate(db: SQLiteDatabase) {
  db.execSQL("CREATE TABLE courses(id INTEGER PRIMARY KEY, name TEXT NOT NULL, faculty TEXT NOT NULL)")
  db.execSQL("CREATE TABLE faculty(id INTEGER PRIMARY KEY, name TEXT NOT NULL)")
  db.execSQL("CREATE TABLE progress(student TEXT, course INTEGER, score INTEGER DEFAULT -1, PRIMARY KEY(student,course))")
  db.execSQL("INSERT INTO faculty(name) VALUES ('Demo Instructor')")
  db.execSQL("INSERT INTO courses(name,faculty) VALUES ('Android Basics','Demo Instructor'),('SQL Basics','Demo Instructor')")
 }
 override fun onUpgrade(db: SQLiteDatabase, oldVersion:Int,newVersion:Int) {}
}
class MainActivity: Activity() {
 private lateinit var store: Store
 private lateinit var body: LinearLayout
 private var student = ""
 override fun onCreate(state: Bundle?) { super.onCreate(state); store=Store(this); login() }
 private fun screen(title:String) {
  val scroll=ScrollView(this); body=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(32,40,32,32); setBackgroundColor(Color.rgb(245,247,252)) }; scroll.addView(body); setContentView(scroll); text(title,28)
 }
 private fun text(s:String,size:Int=16) { body.addView(TextView(this).apply { text=s; textSize=size.toFloat(); setTextColor(Color.rgb(30,42,70)); setPadding(0,16,0,16) }) }
 private fun button(s:String,action:()->Unit) { body.addView(Button(this).apply { text=s; isAllCaps=false; setOnClickListener { action() } }) }
 private fun input(hintText:String):EditText = EditText(this).apply { hint=hintText; setSingleLine(); body.addView(this) }
 private fun notice(s:String) { Toast.makeText(this,s,Toast.LENGTH_SHORT).show() }
 private fun login() { screen("Learnify | Demo access"); text("Local demonstration only. No secure authentication."); val name=input("Student name"); button("Enter as student") { student=name.text.toString().trim(); if(student.isEmpty()) notice("Enter your name") else studentHome() }; button("Enter as demo admin") { admin() } }
 private fun admin() { screen("Admin dashboard"); val f=input("Faculty name"); button("Add faculty") { val n=f.text.toString().trim(); if(n.isNotEmpty()) { store.writableDatabase.execSQL("INSERT INTO faculty(name) VALUES (?)",arrayOf(n)); admin() } }; val c=input("Course title"); val names=mutableListOf<String>(); store.readableDatabase.rawQuery("SELECT name FROM faculty ORDER BY name",null).use { while(it.moveToNext()) names.add(it.getString(0)) }; val spinner=Spinner(this); spinner.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,names); body.addView(spinner); button("Add course") { val n=c.text.toString().trim(); if(n.isNotEmpty() && spinner.selectedItem!=null) { store.writableDatabase.execSQL("INSERT INTO courses(name,faculty) VALUES (?,?)",arrayOf(n,spinner.selectedItem.toString())); admin() } }; text("Courses",22); store.readableDatabase.rawQuery("SELECT name,faculty FROM courses",null).use { while(it.moveToNext()) text(it.getString(0)+" — "+it.getString(1)) }; button("Sign out") { login() } }
 private fun studentHome() { screen("Welcome, $student"); text("Available courses",22); store.readableDatabase.rawQuery("SELECT id,name,faculty FROM courses",null).use { while(it.moveToNext()) { val id=it.getInt(0); val name=it.getString(1); text(name+" — "+it.getString(2)); button("Open / enroll") { store.writableDatabase.execSQL("INSERT OR IGNORE INTO progress(student,course) VALUES (?,?)",arrayOf(student,id)); course(id,name) } } }; button("Sign out") { login() } }
 private fun course(id:Int,name:String) { screen(name); text("Sample lesson: review basic software and database concepts."); var score=-1; store.readableDatabase.rawQuery("SELECT score FROM progress WHERE student=? AND course=?",arrayOf(student,id.toString())).use { if(it.moveToFirst()) score=it.getInt(0) }; text(if(score<0) "Assessment pending" else "Latest score: $score / 2"); button("Take assessment") { quiz(id,name) }; if(score==2) button("View certificate") { screen("Demo completion certificate"); text("Awarded to $student for completing $name",24); text("Practice certificate — not an accredited qualification."); button("Back") { course(id,name) } }; button("All courses") { studentHome() } }
 private fun quiz(id:Int,name:String) { screen("Assessment: $name"); val questions=listOf("Which language is used in Android development?" to listOf("Kotlin","HTML only","SQL only"),"Which is a local relational database?" to listOf("SQLite","JPEG","CSS")); val groups=questions.map { (q,answers)-> text(q); RadioGroup(this).apply { answers.forEachIndexed { index,a -> addView(RadioButton(this@MainActivity).apply { this.id=index+1; text=a }) }; body.addView(this) } }; button("Submit") { if(groups.any { it.checkedRadioButtonId==-1 }) notice("Answer all questions") else { val score=groups.count { it.checkedRadioButtonId==1 }; store.writableDatabase.execSQL("UPDATE progress SET score=? WHERE student=? AND course=?",arrayOf(score,student,id)); course(id,name) } }; button("Cancel") { course(id,name) } }
 override fun onDestroy() { store.close(); super.onDestroy() }
}
