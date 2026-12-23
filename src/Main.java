package local.soda.helper;

import android.app.*;
import android.content.*;
import android.os.*;
import android.widget.*;

public class Main extends Activity {
  public void onCreate(Bundle b) {
    super.onCreate(b);
    LinearLayout l = new LinearLayout(this);
    l.setOrientation(1);
    l.setPadding(55, 180, 55, 80);
    l.setBackgroundColor(0xfff0f6f5);
    TextView v = new TextView(this);
    v.setTextSize(19);
    v.setTextColor(0xff123932);
    v.setLineSpacing(8, 1);
    v.setText(
        "汽水点击助手    0.3\n\n"
            + "小米 17  ·  竖屏测试版\n\n"
            + "开启无障碍服务后返回这里，显示控制条。切到汽水音乐的广告页，再点「开始」。\n\n"
            + "助手会读取前台应用名称，在汽水音乐中截屏识别并点击直播间关闭键、优惠券关闭键、领取成功旁的 × 和领取奖励。截图仅在内存处理。\n\n"
            + "默认无限循环。可点「暂停」或「停止并隐藏」。切换应用或连续 2 分钟没有新操作时自动暂停。请留意误触及平台活动规则。\n\n");
    l.addView(v);
    Button a = new Button(this);
    a.setText("1    打开无障碍设置");
    a.setOnClickListener(
        z -> startActivity(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)));
    l.addView(a);
    Button c = new Button(this);
    c.setText("2    显示控制条");
    c.setOnClickListener(
        z -> {
          if (Helper.self != null) Helper.self.show();
          else Toast.makeText(this, "请先启用汽水点击助手服务", 1).show();
        });
    l.addView(c);
    ScrollView s = new ScrollView(this);
    s.addView(l);
    setContentView(s);
  }
}
