package io.github.pixelsuite;
import android.app.Activity;
import android.graphics.*;
import android.view.*;
import android.widget.*;
final class ProfileHeader extends LinearLayout {
 private final boolean dark,black;

 static final int TITLE_SP=32;static final float TITLE_DOWN_DP=4.5f;
 private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private TextView label(Activity a,String value,int size,int color,String family){TextView t=new TextView(a);t.setText(I18n.cs(value));t.setTextSize(size);t.setTextColor(color);t.setTypeface(Typeface.create(family,0));t.setIncludeFontPadding(false);t.setSingleLine(true);t.setGravity(Gravity.CENTER);return t;}
 ProfileHeader(Activity a){super(a);dark=FrostedSurface.dark(a);black=AppSurfaces.active(a);setOrientation(VERTICAL);setGravity(Gravity.CENTER_HORIZONTAL);setPadding(dp(4),dp(36),dp(4),dp(24));
  int ink=dark||black?0xffe6e6ea:0xff1f1f1f;
  final int page=a instanceof SettingsActivity?((SettingsActivity)a).pageColor():(black?0xff000000:dark?0xff121212:0xfff2f0f5);
  LinearLayout title=new LinearLayout(a);title.setGravity(Gravity.CENTER);title.setBaselineAligned(false);
  TextView pixel=label(a,"Pixel",TITLE_SP,ink,"sans-serif"),suite=label(a,"Suite",TITLE_SP,ink,"sans-serif");pixel.setLetterSpacing(-.015f);suite.setLetterSpacing(-.015f);title.addView(pixel);

  {android.text.TextPaint was=new android.text.TextPaint();was.setTypeface(Typeface.create("sans-serif",0));was.setTextSize(34*getResources().getDisplayMetrics().scaledDensity);Paint.FontMetricsInt fm=was.getFontMetricsInt();title.setMinimumHeight(fm.descent-fm.ascent);}
  FrameLayout logo=new FrameLayout(a);logo.setContentDescription(I18n.cs("Pixel Suite logo"));
  final AppFrost logoGlass=AppFrost.pill(logo,new View(a),dp(15),page);logo.setBackground(logoGlass);
  logo.setOutlineProvider(new ViewOutlineProvider(){@Override public void getOutline(View v,Outline o){o.setOval(0,0,v.getWidth(),v.getHeight());}});logo.setElevation(black?0:dp(3));
  logo.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View v){}public void onViewDetachedFromWindow(View v){logoGlass.release();}});
  ImageView mark=new ImageView(a);mark.setImageDrawable(SuiteIcon.live(a,ink));mark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);logo.addView(mark,new FrameLayout.LayoutParams(-1,-1));
  PixelStack.attach(a,logo,mark,pixel,suite,ink,page,dark,black);
  LayoutParams lp=new LayoutParams(dp(30),dp(30));lp.leftMargin=lp.rightMargin=dp(7);title.addView(logo,lp);title.addView(suite);addView(title);
  final TextView suiteText=suite;postDelayed(()->checkRoom(a,suiteText),700);
  TextView tagline=label(a,HomeLayout.TAGLINE,18,dark||black?0xffa8a8b0:0xff55555c,"sans-serif");lp=new LayoutParams(-2,-2);lp.topMargin=dp(8);addView(tagline,lp);
 }

 private void checkRoom(Activity a,TextView suite){
  try{
   if(!suite.isAttachedToWindow()||suite.getWidth()<=0)return;
   LanguagePill pill=findPill(a.getWindow().getDecorView());android.graphics.RectF p=new android.graphics.RectF();
   if(pill==null||!pill.pillInWindow(p))return;
   int[] at=new int[2];suite.getLocationInWindow(at);
   float left=at[0],right=at[0]+suite.getWidth(),top=at[1];
   if(right>p.left&&left<p.right&&top<p.bottom)Health.problem("ProfileHeader","title under the language pill","the home page title reaches "+Math.round(p.bottom-top)+" px under the language pill (title top "+Math.round(top)+", pill bottom "+Math.round(p.bottom)+", font scale "+getResources().getConfiguration().fontScale+")");
  }catch(Throwable t){Health.caught(t);}
 }
 private static LanguagePill findPill(View v){
  if(v instanceof LanguagePill)return (LanguagePill)v;
  if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){LanguagePill f=findPill(g.getChildAt(i));if(f!=null)return f;}}
  return null;
 }
}
