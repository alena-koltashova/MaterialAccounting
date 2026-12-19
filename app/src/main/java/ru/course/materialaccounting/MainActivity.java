package ru.course.materialaccounting;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.*;
import android.content.*;
import java.util.*;
import java.security.MessageDigest;
import java.security.SecureRandom;

public class MainActivity extends Activity {
    private DbHelper db;
    private LinearLayout root, content, nav;
    private final int navy=Color.rgb(19,48,74), teal=Color.rgb(23,126,133), bg=Color.rgb(244,247,250), muted=Color.rgb(105,122,139), ink=Color.rgb(35,55,72), green=Color.rgb(35,139,104), orange=Color.rgb(218,132,55);
    private android.content.SharedPreferences prefs, profilePrefs;
    private String loggedUser="", activeTab="Главная";

    @Override public void onCreate(Bundle b){
        super.onCreate(b); getWindow().setStatusBarColor(navy); getWindow().setNavigationBarColor(navy);
        db=new DbHelper(this); prefs=getSharedPreferences("auth_session",MODE_PRIVATE);
        String saved=prefs.getString("username",null);
        if(saved!=null&&db.userExists(saved)){loggedUser=saved;profilePrefs=getSharedPreferences("profile_"+loggedUser,MODE_PRIVATE);buildShell();showDashboard();}else showAuth();
    }
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density);}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private GradientDrawable strokeShape(int color,int stroke,int radius){GradientDrawable d=shape(color,radius);d.setStroke(dp(1),stroke);return d;}
    private void pad(View v,int p){v.setPadding(dp(p),dp(p),dp(p),dp(p));}
    private void space(LinearLayout parent,int h){View v=new View(this);parent.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    private TextView actionButton(String s,Runnable action){TextView b=text(s,15,Color.WHITE,true);b.setGravity(Gravity.CENTER);b.setBackground(shape(teal,14));pad(b,14);b.setElevation(dp(2));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(6),0,dp(6));b.setOnClickListener(v->action.run());return b;}
    private EditText input(String hint,String value,boolean password){EditText e=new EditText(this);e.setSingleLine(true);e.setText(value==null?"":value);e.setHint(hint);e.setTextSize(15);e.setPadding(dp(14),dp(11),dp(14),dp(11));e.setBackground(strokeShape(Color.WHITE,Color.rgb(220,228,235),12));if(password)e.setInputType(129);return e;}
    private void addField(LinearLayout parent,String label,EditText field){parent.addView(text(label,12,muted,true));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(5),0,dp(14));parent.addView(field,lp);}
    private LinearLayout panel(){LinearLayout p=vertical();p.setPadding(dp(18),dp(18),dp(18),dp(18));p.setBackground(shape(Color.WHITE,20));p.setElevation(dp(2));return p;}

    // AUTH: login and registration are separate full screens, not dismissible dialogs.
    private void showAuth(){
        root=vertical();root.setBackgroundColor(bg);setContentView(root);
        LinearLayout top=vertical();top.setGravity(Gravity.CENTER);top.setPadding(dp(24),dp(36),dp(24),dp(24));top.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{navy,teal}));
        ImageView logo=new ImageView(this);logo.setImageResource(ru.course.materialaccounting.R.drawable.ic_material_logo);top.addView(logo,new LinearLayout.LayoutParams(dp(88),dp(88)));
        TextView brand=text("МАТЕРИАЛЬНЫЙ УЧЁТ",14,Color.WHITE,true);brand.setLetterSpacing(.12f);brand.setPadding(0,dp(12),0,dp(4));top.addView(brand);
        top.addView(text("Контроль запасов предприятия",13,0xFFDCECEF,false));root.addView(top,new LinearLayout.LayoutParams(-1,dp(230)));
        ScrollView scroll=new ScrollView(this);LinearLayout body=vertical();body.setPadding(dp(22),dp(22),dp(22),dp(24));scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout p=panel();body.addView(p);
        p.addView(text("С возвращением",24,navy,true));space(p,5);p.addView(text("Войдите, чтобы продолжить работу со складом.",13,muted,false));space(p,18);
        EditText login=input("Логин","",false),pass=input("Пароль","",true);addField(p,"ЛОГИН",login);addField(p,"ПАРОЛЬ",pass);
        p.addView(actionButton("Войти в систему",()->{
            String u=login.getText().toString().trim(),pw=pass.getText().toString();
            if(u.isEmpty()||pw.isEmpty()){toast("Заполните логин и пароль.");return;}
            String salt=db.getSalt(u);if(salt!=null&&db.checkPassword(u,hashPassword(pw,salt)))enterApp(u);else toast("Неверный логин или пароль.");
        }));
        space(body,14);LinearLayout reg=panel();body.addView(reg);reg.addView(text("Впервые в приложении?",16,ink,true));space(reg,4);reg.addView(text("Создайте учётную запись сотрудника.",13,muted,false));space(reg,10);
        TextView go=text("Создать аккаунт  →",15,teal,true);reg.addView(go);go.setOnClickListener(v->showRegistration());
    }
    private void showRegistration(){
        root=vertical();root.setBackgroundColor(bg);setContentView(root);
        LinearLayout header=horizontal();header.setBackgroundColor(navy);header.setPadding(dp(18),dp(18),dp(18),dp(18));
        TextView back=text("‹",34,Color.WHITE,false);header.addView(back);back.setOnClickListener(v->showAuth());
        LinearLayout titles=vertical();titles.setPadding(dp(12),0,0,0);titles.addView(text("Регистрация",23,Color.WHITE,true));titles.addView(text("Новая учётная запись сотрудника",12,0xFFDCECEF,false));header.addView(titles);root.addView(header);
        ScrollView scroll=new ScrollView(this);LinearLayout body=vertical();body.setPadding(dp(20),dp(20),dp(20),dp(24));scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout p=panel();body.addView(p);p.addView(text("Данные для входа",18,navy,true));space(p,14);
        EditText username=input("От 3 символов","",false),password=input("Не менее 6 символов","",true),confirm=input("Повторите пароль","",true);
        addField(p,"ЛОГИН",username);addField(p,"ПАРОЛЬ",password);addField(p,"ПОДТВЕРЖДЕНИЕ ПАРОЛЯ",confirm);
        TextView error=text("",12,Color.rgb(190,65,65),true);p.addView(error);space(p,8);
        p.addView(actionButton("Зарегистрироваться",()->{
            String u=username.getText().toString().trim(),pw=password.getText().toString(),cf=confirm.getText().toString();String message="";
            if(u.length()<3)message="Логин должен содержать минимум 3 символа.";
            else if(pw.length()<6)message="Пароль должен содержать минимум 6 символов.";
            else if(!pw.equals(cf))message="Пароли не совпадают.";
            else if(db.userExists(u))message="Этот логин уже занят. Придумайте другой.";
            if(!message.isEmpty()){error.setText(message);return;}
            String salt=randomSalt();if(db.registerUser(u,salt,hashPassword(pw,salt)))enterApp(u);else error.setText("Не удалось создать аккаунт. Попробуйте ещё раз.");
        }));
        space(body,12);TextView hint=text("Все поля обязательны. После регистрации вы сможете заполнить профиль предприятия.",12,muted,false);body.addView(hint);
    }
    private void enterApp(String u){loggedUser=u;prefs.edit().putString("username",u).apply();profilePrefs=getSharedPreferences("profile_"+loggedUser,MODE_PRIVATE);buildShell();showDashboard();}
    private String randomSalt(){byte[] b=new byte[16];new SecureRandom().nextBytes(b);StringBuilder s=new StringBuilder();for(byte x:b)s.append(String.format(Locale.US,"%02x",x));return s.toString();}
    private String hashPassword(String p,String salt){try{MessageDigest md=MessageDigest.getInstance("SHA-256");byte[] b=md.digest((salt+p).getBytes("UTF-8"));StringBuilder s=new StringBuilder();for(byte x:b)s.append(String.format(Locale.US,"%02x",x));return s.toString();}catch(Exception e){throw new RuntimeException(e);}}

    private void buildShell(){
        root=vertical();root.setBackgroundColor(bg);setContentView(root);
        LinearLayout header=horizontal();header.setPadding(dp(18),dp(16),dp(18),dp(16));header.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{navy,teal}));
        LinearLayout titles=vertical();titles.addView(text("MATERIAL CONTROL",11,0xFFBDE0E3,true));titles.addView(text("Учёт материалов",21,Color.WHITE,true));header.addView(titles,new LinearLayout.LayoutParams(0,-2,1));
        TextView avatar=text(initials(),14,navy,true);avatar.setGravity(Gravity.CENTER);avatar.setBackground(shape(Color.WHITE,30));header.addView(avatar,new LinearLayout.LayoutParams(dp(42),dp(42)));avatar.setOnClickListener(v->showProfile());root.addView(header);
        content=vertical();content.setPadding(dp(17),dp(17),dp(17),dp(18));ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        nav=horizontal();nav.setPadding(dp(5),dp(8),dp(5),dp(8));nav.setBackgroundColor(Color.WHITE);nav.setElevation(dp(12));root.addView(nav);
        addNav("⌂","Главная");addNav("▦","Склад");addNav("↻","Операции");addNav("●","Профиль");
    }
    private String initials(){String n=profilePrefs==null?"":profilePrefs.getString("fullName","");if(n.trim().isEmpty())n=loggedUser;return n.substring(0,1).toUpperCase(Locale.getDefault());}
    private void addNav(String icon,String label){
        LinearLayout item=vertical();item.setGravity(Gravity.CENTER);item.setPadding(dp(3),dp(5),dp(3),dp(5));boolean selected=label.equals(activeTab);item.setBackground(shape(selected?0xFFE6F3F3:Color.WHITE,13));
        TextView i=text(icon,21,selected?teal:muted,true);i.setGravity(Gravity.CENTER);item.addView(i);TextView t=text(label,10,selected?teal:muted,selected);t.setGravity(Gravity.CENTER);item.addView(t);
        nav.addView(item,new LinearLayout.LayoutParams(0,-2,1));item.setOnClickListener(v->{activeTab=label;if(label.equals("Главная"))showDashboard();else if(label.equals("Склад"))showInventory();else if(label.equals("Операции"))showHistory();else showProfile();});
    }
    private void refreshNav(){if(nav==null)return;nav.removeAllViews();addNav("⌂","Главная");addNav("▦","Склад");addNav("↻","Операции");addNav("●","Профиль");}
    private void base(String title,String subtitle){content.removeAllViews();content.addView(text(title,25,navy,true));TextView sub=text(subtitle,13,muted,false);sub.setPadding(0,dp(5),0,dp(17));content.addView(sub);}
    private void card(String label,String value,int color,String icon){LinearLayout box=panel();LinearLayout row=horizontal();LinearLayout words=vertical();words.addView(text(label,13,muted,false));TextView val=text(value,24,color,true);val.setPadding(0,dp(5),0,0);words.addView(val);row.addView(words,new LinearLayout.LayoutParams(0,-2,1));TextView badge=text(icon,23,teal,true);badge.setGravity(Gravity.CENTER);badge.setBackground(shape(0xFFE6F3F3,14));row.addView(badge,new LinearLayout.LayoutParams(dp(48),dp(48)));box.addView(row);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,0,0,dp(11));content.addView(box,lp);}
    private void showDashboard(){activeTab="Главная";refreshNav();base("Обзор склада","Актуальное состояние расходных материалов");
        TextView welcome=text("Здравствуйте, "+profilePrefs.getString("fullName",loggedUser)+"!",16,ink,true);content.addView(welcome);space(content,12);
        card("Позиций в каталоге",String.valueOf(db.countMaterials()),navy,"▦");card("Стоимость запасов",money(db.totalValue()),teal,"₽");card("Низкий остаток",String.valueOf(db.countLow()),db.countLow()>0?orange:green,"!");
        LinearLayout section=horizontal();section.addView(text("Требуют внимания",17,navy,true));content.addView(section);space(content,8);
        ArrayList<Material> low=db.getLowMaterials();if(low.isEmpty()){LinearLayout ok=panel();ok.addView(text("✓  Все остатки в норме",14,green,true));content.addView(ok);}else for(Material m:low){LinearLayout item=panel();item.addView(text(m.name,15,ink,true));item.addView(text("Остаток: "+fmt(m.quantity)+" "+m.unit+" · минимум: "+fmt(m.minQuantity),12,orange,false));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,0,0,dp(8));content.addView(item,lp);}
        space(content,8);content.addView(actionButton("＋  Добавить материал",()->materialDialog(null)));}
    private void showInventory(){activeTab="Склад";refreshNav();base("Склад","Каталог расходных материалов предприятия");EditText search=input("Поиск по названию или категории","",false);content.addView(search);space(content,10);LinearLayout list=vertical();content.addView(list);
        Runnable refresh=()->{list.removeAllViews();for(Material m:db.getMaterials(search.getText().toString())){LinearLayout item=panel();item.addView(text(m.name,16,navy,true));space(item,4);item.addView(text(m.category+"  ·  "+fmt(m.quantity)+" "+m.unit+"  ·  "+money(m.price)+" / ед.",12,muted,false));TextView status=text(m.quantity<=m.minQuantity?"● Низкий остаток":"● В норме",12,m.quantity<=m.minQuantity?orange:green,true);status.setPadding(0,dp(8),0,dp(5));item.addView(status);LinearLayout actions=horizontal();TextView edit=text("Изменить",13,teal,true),op=text("Поступление / списание",13,teal,true),del=text("Удалить",13,Color.rgb(190,65,65),true);actions.addView(edit);actions.addView(op);actions.addView(del);item.addView(actions);edit.setOnClickListener(v->materialDialog(m));op.setOnClickListener(v->operationDialog(m));del.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Удалить материал?").setMessage(m.name+" и его историю операций будут удалены.").setNegativeButton("Отмена",null).setPositiveButton("Удалить",(d,w)->{db.deleteMaterial(m.id);showInventory();}).show());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,0,0,dp(9));list.addView(item,lp);}if(list.getChildCount()==0)list.addView(text("Материалы не найдены.",14,muted,false));};
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){refresh.run();}public void afterTextChanged(Editable e){}});refresh.run();space(content,8);content.addView(actionButton("＋  Добавить материал",()->materialDialog(null)));}
    private void materialDialog(Material m){LinearLayout f=vertical();f.setPadding(dp(8),dp(4),dp(8),0);EditText name=input("Название",m==null?"":m.name,false),cat=input("Категория",m==null?"":m.category,false),unit=input("Единица измерения",m==null?"шт.":m.unit,false),qty=input("Текущее количество",m==null?"0":fmt(m.quantity),false),min=input("Минимальный остаток",m==null?"0":fmt(m.minQuantity),false),price=input("Цена за единицу, ₽",m==null?"0":fmt(m.price),false);qty.setInputType(8194);min.setInputType(8194);price.setInputType(8194);f.addView(name);f.addView(cat);f.addView(unit);f.addView(qty);f.addView(min);f.addView(price);new AlertDialog.Builder(this).setTitle(m==null?"Новый материал":"Редактирование").setView(f).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",(d,w)->{try{String n=name.getText().toString().trim(),c=cat.getText().toString().trim(),u=unit.getText().toString().trim();double q=num(qty),mn=num(min),p=num(price);if(n.isEmpty()||u.isEmpty()||q<0||mn<0||p<0)throw new Exception();if(m==null)db.addMaterial(n,c,u,q,mn,p);else db.updateMaterial(m.id,n,c,u,q,mn,p);showInventory();}catch(Exception e){toast("Проверьте поля и числовые значения.");}}).show();}
    private void operationDialog(Material m){LinearLayout f=vertical();f.setPadding(dp(8),dp(4),dp(8),0);Spinner type=new Spinner(this);type.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Поступление","Списание"}));f.addView(type);EditText amount=input("Количество","1",false),note=input("Основание / комментарий","",false);amount.setInputType(8194);f.addView(amount);f.addView(note);new AlertDialog.Builder(this).setTitle("Движение: "+m.name).setView(f).setNegativeButton("Отмена",null).setPositiveButton("Провести",(d,w)->{try{boolean ok=db.makeOperation(m.id,type.getSelectedItem().toString(),num(amount),note.getText().toString().trim());toast(ok?"Операция проведена.":"Проверьте количество и остаток.");showInventory();}catch(Exception e){toast("Введите корректное количество.");}}).show();}
    private void showHistory(){activeTab="Операции";refreshNav();base("Операции","История поступлений и списаний");ArrayList<String[]> rows=db.getOperations();if(rows.isEmpty()){LinearLayout empty=panel();empty.addView(text("Пока нет операций",16,navy,true));empty.addView(text("Поступления и списания появятся здесь после оформления.",13,muted,false));content.addView(empty);}for(String[] r:rows){LinearLayout box=panel();boolean incoming="Поступление".equals(r[1]);box.addView(text(r[0]+" · "+r[1],15,navy,true));TextView amount=text((incoming?"+":"−")+fmt(Double.parseDouble(r[2])),16,incoming?green:orange,true);amount.setPadding(0,dp(5),0,dp(3));box.addView(amount);box.addView(text((r[3]==null?"":r[3])+"\n"+(r[4]==null?"":r[4]),11,muted,false));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,0,0,dp(8));content.addView(box,lp);}}

    private void showProfile(){activeTab="Профиль";refreshNav();base("Профиль","Информация о сотруднике и предприятии");LinearLayout hero=panel();LinearLayout row=horizontal();TextView avatar=text(initials(),25,Color.WHITE,true);avatar.setGravity(Gravity.CENTER);avatar.setBackground(shape(teal,40));row.addView(avatar,new LinearLayout.LayoutParams(dp(58),dp(58)));LinearLayout names=vertical();names.setPadding(dp(13),0,0,0);names.addView(text(profilePrefs.getString("fullName",loggedUser),18,navy,true));names.addView(text("Логин: "+loggedUser,12,muted,false));row.addView(names);hero.addView(row);content.addView(hero);space(content,12);
        LinearLayout form=panel();form.addView(text("Данные профиля",18,navy,true));space(form,12);
        EditText full=input("Фамилия и имя",profilePrefs.getString("fullName",""),false),company=input("Название предприятия",profilePrefs.getString("company",""),false),position=input("Должность",profilePrefs.getString("position",""),false),phone=input("Телефон",profilePrefs.getString("phone",""),false),email=input("Электронная почта",profilePrefs.getString("email",""),false),about=input("Дополнительная информация",profilePrefs.getString("about",""),false);
        addField(form,"ФИО",full);addField(form,"ПРЕДПРИЯТИЕ",company);addField(form,"ДОЛЖНОСТЬ",position);addField(form,"ТЕЛЕФОН",phone);addField(form,"EMAIL",email);addField(form,"О СЕБЕ / ПРИМЕЧАНИЕ",about);
        form.addView(actionButton("Сохранить профиль",()->{profilePrefs.edit().putString("fullName",full.getText().toString().trim()).putString("company",company.getText().toString().trim()).putString("position",position.getText().toString().trim()).putString("phone",phone.getText().toString().trim()).putString("email",email.getText().toString().trim()).putString("about",about.getText().toString().trim()).apply();toast("Профиль сохранён.");showProfile();}));content.addView(form);space(content,12);TextView logout=text("Выйти из аккаунта",14,Color.rgb(190,65,65),true);logout.setGravity(Gravity.CENTER);logout.setPadding(0,dp(14),0,dp(14));content.addView(logout);logout.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Выйти из аккаунта?").setNegativeButton("Отмена",null).setPositiveButton("Выйти",(d,w)->{prefs.edit().remove("username").apply();loggedUser="";showAuth();}).show());}
    private double num(EditText e){return Double.parseDouble(e.getText().toString().trim().replace(',','.'));}
    private String fmt(double v){return v==(long)v?String.valueOf((long)v):String.format(Locale.getDefault(),"%.2f",v);}
    private String money(double v){return String.format(Locale.getDefault(),"%,.2f ₽",v);}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    @Override protected void onDestroy(){if(db!=null)db.close();super.onDestroy();}
}
