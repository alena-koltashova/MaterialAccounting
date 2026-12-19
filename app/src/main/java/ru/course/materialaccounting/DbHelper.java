package ru.course.materialaccounting;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import java.util.*;

public class DbHelper extends SQLiteOpenHelper {
    public DbHelper(Context context) { super(context, "materials.db", null, 2); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users(id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE NOT NULL, password_hash TEXT NOT NULL, salt TEXT NOT NULL)");
        db.execSQL("CREATE TABLE materials(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, category TEXT, unit TEXT, quantity REAL NOT NULL, min_quantity REAL NOT NULL, price REAL NOT NULL)");
        db.execSQL("CREATE TABLE operations(id INTEGER PRIMARY KEY AUTOINCREMENT, material_id INTEGER, material_name TEXT, type TEXT, amount REAL, note TEXT, created_at TEXT DEFAULT (datetime('now','localtime')))");
        seed(db, "Бумага А4", "Канцелярия", "пач.", 24, 5, 320);
        seed(db, "Картридж для принтера", "Офисная техника", "шт.", 3, 2, 1850);
        seed(db, "Перчатки защитные", "Средства защиты", "пар", 12, 4, 140);
        seed(db, "Моющее средство", "Хозяйственные товары", "л", 2, 5, 260);
        seed(db, "Маркер перманентный", "Канцелярия", "шт.", 18, 6, 75);
    }
    private void seed(SQLiteDatabase db, String n, String c, String u, double q, double m, double p) {
        ContentValues v=new ContentValues(); v.put("name",n); v.put("category",c); v.put("unit",u);
        v.put("quantity",q); v.put("min_quantity",m); v.put("price",p); db.insert("materials",null,v);
    }
    @Override public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion) {
        if(oldVersion<2) db.execSQL("CREATE TABLE IF NOT EXISTS users(id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE NOT NULL, password_hash TEXT NOT NULL, salt TEXT NOT NULL)");
    }
    public boolean registerUser(String u,String salt,String hash) {
        ContentValues v=new ContentValues(); v.put("username",u); v.put("salt",salt); v.put("password_hash",hash);
        return getWritableDatabase().insert("users",null,v)!=-1;
    }
    public boolean userExists(String u) {
        Cursor c=getReadableDatabase().rawQuery("SELECT id FROM users WHERE username=? COLLATE NOCASE",new String[]{u});
        try{return c.moveToFirst();}finally{c.close();}
    }
    public String getSalt(String u) {
        Cursor c=getReadableDatabase().rawQuery("SELECT salt FROM users WHERE username=? COLLATE NOCASE",new String[]{u});
        try{return c.moveToFirst()?c.getString(0):null;}finally{c.close();}
    }
    public boolean checkPassword(String u,String h) {
        Cursor c=getReadableDatabase().rawQuery("SELECT id FROM users WHERE username=? COLLATE NOCASE AND password_hash=?",new String[]{u,h});
        try{return c.moveToFirst();}finally{c.close();}
    }
    public long addMaterial(String n,String c,String u,double q,double min,double p) {
        ContentValues v=new ContentValues(); v.put("name",n);v.put("category",c);v.put("unit",u);v.put("quantity",q);v.put("min_quantity",min);v.put("price",p);
        return getWritableDatabase().insert("materials",null,v);
    }
    public int updateMaterial(long id,String n,String c,String u,double q,double min,double p) {
        ContentValues v=new ContentValues();v.put("name",n);v.put("category",c);v.put("unit",u);v.put("quantity",q);v.put("min_quantity",min);v.put("price",p);
        return getWritableDatabase().update("materials",v,"id=?",new String[]{String.valueOf(id)});
    }
    public void deleteMaterial(long id) {
        SQLiteDatabase d=getWritableDatabase();d.delete("operations","material_id=?",new String[]{String.valueOf(id)});
        d.delete("materials","id=?",new String[]{String.valueOf(id)});
    }
    public ArrayList<Material> getMaterials(String search) {
        ArrayList<Material> a=new ArrayList<>(); Cursor c=getReadableDatabase().rawQuery("SELECT * FROM materials WHERE name LIKE ? OR category LIKE ? ORDER BY name",new String[]{"%"+search+"%","%"+search+"%"});
        try{while(c.moveToNext())a.add(readMaterial(c));}finally{c.close();}return a;
    }
    private Material readMaterial(Cursor c){return new Material(c.getLong(0),c.getString(1),c.getString(2),c.getString(3),c.getDouble(4),c.getDouble(5),c.getDouble(6));}
    public Material getMaterial(long id) {
        Cursor c=getReadableDatabase().rawQuery("SELECT * FROM materials WHERE id=?",new String[]{String.valueOf(id)});
        try{return c.moveToFirst()?readMaterial(c):null;}finally{c.close();}
    }
    public boolean makeOperation(long id,String type,double amount,String note) {
        if(amount<=0)return false; SQLiteDatabase d=getWritableDatabase();d.beginTransaction();
        try{
            Material m=getMaterial(id);if(m==null||("Списание".equals(type)&&m.quantity<amount))return false;
            ContentValues v=new ContentValues();v.put("quantity","Поступление".equals(type)?m.quantity+amount:m.quantity-amount);
            d.update("materials",v,"id=?",new String[]{String.valueOf(id)});
            ContentValues op=new ContentValues();op.put("material_id",id);op.put("material_name",m.name);op.put("type",type);op.put("amount",amount);op.put("note",note);
            d.insert("operations",null,op);d.setTransactionSuccessful();return true;
        }finally{d.endTransaction();}
    }
    public ArrayList<String[]> getOperations() {
        ArrayList<String[]> a=new ArrayList<>();Cursor c=getReadableDatabase().rawQuery("SELECT material_name,type,amount,note,created_at FROM operations ORDER BY id DESC LIMIT 100",null);
        try{while(c.moveToNext())a.add(new String[]{c.getString(0),c.getString(1),String.valueOf(c.getDouble(2)),c.getString(3),c.getString(4)});}finally{c.close();}return a;
    }
    public int countMaterials(){Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM materials",null);try{c.moveToFirst();return c.getInt(0);}finally{c.close();}}
    public int countLow(){Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM materials WHERE quantity<=min_quantity",null);try{c.moveToFirst();return c.getInt(0);}finally{c.close();}}
    public double totalValue(){Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(quantity*price),0) FROM materials",null);try{c.moveToFirst();return c.getDouble(0);}finally{c.close();}}
    public ArrayList<Material> getLowMaterials(){
        ArrayList<Material>a=new ArrayList<>();Cursor c=getReadableDatabase().rawQuery("SELECT * FROM materials WHERE quantity<=min_quantity ORDER BY quantity",null);
        try{while(c.moveToNext())a.add(readMaterial(c));}finally{c.close();}return a;
    }
}
