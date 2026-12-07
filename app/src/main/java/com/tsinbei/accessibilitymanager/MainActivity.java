package com.tsinbei.accessibilitymanager;

import android.app.*; import android.content.*; import android.os.*; import android.provider.Settings; import android.view.*; import android.widget.*; import java.util.*;

public final class MainActivity extends Activity {
  private LinearLayout list; private TextView status;
  @Override public void onCreate(Bundle state) { super.onCreate(state); buildUi(); refresh(); }
  private void buildUi() { LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(32,36,32,24);
    TextView title=new TextView(this); title.setText("Accessibility Manager"); title.setTextSize(26); title.setTextColor(0xff202124); root.addView(title,new LinearLayout.LayoutParams(-1, -2));
    status=new TextView(this); status.setTextSize(14); status.setPadding(0,12,0,18); root.addView(status,new LinearLayout.LayoutParams(-1,-2));
    Button settings=new Button(this); settings.setText("Open accessibility settings"); settings.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); root.addView(settings,new LinearLayout.LayoutParams(-1,-2));
    Button refresh=new Button(this); refresh.setText("Refresh services"); refresh.setOnClickListener(v -> refresh()); root.addView(refresh,new LinearLayout.LayoutParams(-1,-2));
    list=new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL); ScrollView scroll=new ScrollView(this); scroll.addView(list); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1)); setContentView(root); }
  private void refresh(){ list.removeAllViews(); String raw=Settings.Secure.getString(getContentResolver(),"enabled_accessibility_services"); Set<String> enabled=new HashSet<>(); if(raw!=null) for(String s:raw.split(":")) enabled.add(s.toLowerCase(Locale.ROOT)); List<android.accessibilityservice.AccessibilityServiceInfo> infos=((android.view.accessibility.AccessibilityManager)getSystemService(ACCESSIBILITY_SERVICE)).getInstalledAccessibilityServiceList(); status.setText("Enabled services: "+enabled.size()+"  •  Installed services: "+infos.size()); for(android.accessibilityservice.AccessibilityServiceInfo info:infos){ String id=info.getResolveInfo().serviceInfo.packageName+"/"+info.getResolveInfo().serviceInfo.name; TextView row=new TextView(this); row.setText((info.getResolveInfo().loadLabel(getPackageManager())+"\n"+id+"\n"+(enabled.contains(id.toLowerCase(Locale.ROOT))?"Enabled":"Disabled"))); row.setTextSize(15); row.setPadding(0,18,0,18); list.addView(row); } }
}

