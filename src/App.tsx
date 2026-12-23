import { useMemo, useState } from "react";
import JSZip from "jszip";
import { projectFiles } from "./projectFiles";

const screens = [
  { icon: "🏠", name: "الرئيسية", desc: "شارة القرار 1275، حالة الطالب الحية، نسخ احتياطي JSON، ترامواي متحرك بـ6 محطات." },
  { icon: "💼", name: "التربصات", desc: "اختبار تكيفي (3 مسارات × 9 أسئلة، 45 ث)، رادار Canvas، طلب تربص A4 بـ QR وSHA-256." },
  { icon: "🎞️", name: "مُعرِض", desc: "محرر شرائح بـ6 أنماط، عارض WCAG AAA، تصدير HTML مستقل وPPTX OpenXML وPDF." },
  { icon: "🎓", name: "الأكاديميا", desc: "حاسبة LMD مع التعويض، بنك المحاضرات، ملخصات وQCM، APA/Harvard، استشارات SPSS/R." },
  { icon: "🛒", name: "السوق", desc: "محفظة رقمية، نموذج 80/20، وثائق مختومة بختم ONDA وبصمة SHA-256." },
  { icon: "🗺️", name: "المنحة", desc: "قائمة تفقدية من 5 خطوات وحاسبة أهلية الإيواء والنقل والمنحة لـ15 بلدية." },
  { icon: "📍", name: "المرافق", desc: "28 مرفقاً بإحداثيات GPS، Google Maps، كراء شقق وسيارات وتنقل تشاركي." },
  { icon: "⚖️", name: "القرار 1275", desc: "Business Model Canvas تفاعلي وتحليلات حية + مرشد ذكي يعمل دون إنترنت." },
];

const steps = [
  { n: "1", title: "ارفع الملفات", body: "أنشئ مستودعاً على GitHub وارفع المحتوى بنفس المسارات (Push إلى main)." },
  { n: "2", title: "GitHub Actions", body: "يعمل build-apk.yml تلقائياً: JDK 17 ← Gradle Wrapper 8.7 ← assembleDebug." },
  { n: "3", title: "حمّل الـ APK", body: "من تبويب Actions افتح التشغيل الأخير وحمّل Artifact باسم RafiqStudent-SBA-debug-apk." },
];

const versions = ["Kotlin 1.9.24", "Compose Compiler 1.5.14", "Compose BOM 2024.06.00", "AGP 8.4.2", "Gradle 8.7", "JDK 17", "minSdk 26", "target/compileSdk 34"];

export default function App() {
  const [selected, setSelected] = useState(projectFiles.length - 1);
  const [copied, setCopied] = useState(false);
  const [zipping, setZipping] = useState(false);
  const file = projectFiles[selected];

  const totalLines = useMemo(() => projectFiles.reduce((s, f) => s + f.lines, 0), []);
  const groups = useMemo(() => {
    const m = new Map<string, number[]>();
    projectFiles.forEach((f, i) => m.set(f.group, [...(m.get(f.group) ?? []), i]));
    return Array.from(m.entries());
  }, []);

  const copy = async () => {
    try {
      await navigator.clipboard.writeText(file.content);
    } catch {
      const ta = document.createElement("textarea");
      ta.value = file.content;
      document.body.appendChild(ta);
      ta.select();
      document.execCommand("copy");
      document.body.removeChild(ta);
    }
    setCopied(true);
    setTimeout(() => setCopied(false), 1500);
  };

  const save = (name: string, blob: Blob) => {
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = name;
    a.click();
    setTimeout(() => URL.revokeObjectURL(url), 2000);
  };

  const downloadFile = () => save(file.path.split("/").pop() ?? "file.txt", new Blob([file.content], { type: "text/plain;charset=utf-8" }));

  const downloadZip = async () => {
    setZipping(true);
    const zip = new JSZip();
    projectFiles.forEach((f) => zip.file(f.path, f.content));
    zip.file(".gitignore", "*.iml\n.gradle\n/local.properties\n/.idea\n.DS_Store\n/build\n/app/build\n/captures\n.externalNativeBuild\n.cxx\n");
    const blob = await zip.generateAsync({ type: "blob" });
    save("rafiq-student-sba-android.zip", blob);
    setZipping(false);
  };

  return (
    <div dir="rtl" className="min-h-screen bg-[#0B1120] text-slate-100" style={{ fontFamily: "system-ui, 'Segoe UI', Tahoma, sans-serif" }}>
      {/* aurora glows */}
      <div className="pointer-events-none fixed inset-0 -z-0">
        <div className="absolute -top-40 -right-40 h-[32rem] w-[32rem] rounded-full bg-[#EB8456]/25 blur-3xl" />
        <div className="absolute top-1/2 -left-40 h-[34rem] w-[34rem] rounded-full bg-[#7688F8]/25 blur-3xl" />
      </div>

      <div className="relative z-10 mx-auto max-w-6xl px-4 pb-20 pt-10">
        {/* Hero */}
        <header className="rounded-[2rem] border border-white/15 bg-[#131C31]/80 p-6 shadow-2xl backdrop-blur md:p-10">
          <div className="flex flex-wrap items-center gap-2 text-xs">
            <span className="rounded-full border border-[#FFD60A]/50 bg-[#FFD60A]/15 px-3 py-1 font-bold text-[#FFD60A]">القرار الوزاري 1275</span>
            <span className="rounded-full border border-[#7688F8]/50 bg-[#7688F8]/15 px-3 py-1 font-bold text-[#aab5ff]">com.udl.rafiqstudent</span>
            <span className="rounded-full border border-emerald-400/40 bg-emerald-400/10 px-3 py-1 font-bold text-emerald-300">Offline-First</span>
          </div>
          <h1 className="mt-5 text-3xl font-extrabold leading-tight md:text-5xl">
            رفيق الطالب <span className="bg-gradient-to-l from-[#7688F8] to-[#EB8456] bg-clip-text text-transparent">SBA</span>
          </h1>
          <p className="mt-2 text-lg text-slate-300 md:text-xl">جامعة جيلالي ليابس - سيدي بلعباس • تطبيق أندرويد أصلي (Kotlin + Jetpack Compose)</p>
          <p className="mt-4 max-w-3xl leading-8 text-slate-400">
            مشروع كامل جاهز للبناء السحابي عبر GitHub Actions إلى ملف <code className="rounded bg-black/40 px-1.5 py-0.5 text-[#FFD60A]" dir="ltr">app-debug.apk</code> دون Android Studio.
            يضم 8 شاشات تفاعلية، قاعدة بيانات UDL الموثقة (28 مرفقاً، 15 بلدية، خط الترامواي)، 3 لغات (RTL/LTR) و4 أدوار.
          </p>
          <div className="mt-6 flex flex-wrap gap-3">
            <button onClick={downloadZip} disabled={zipping} className="rounded-2xl bg-gradient-to-l from-[#7688F8] to-[#EB8456] px-6 py-3 font-bold text-white shadow-lg transition hover:scale-[1.03] disabled:opacity-60">
              {zipping ? "جارٍ التجهيز..." : "⬇️ تحميل المشروع كاملاً (ZIP)"}
            </button>
            <a href="#explorer" className="rounded-2xl border border-white/20 bg-white/5 px-6 py-3 font-bold transition hover:bg-white/10">📂 استعراض الملفات</a>
          </div>
          <div className="mt-6 grid grid-cols-2 gap-3 md:grid-cols-4">
            {[
              [String(projectFiles.length), "ملفاً"],
              [totalLines.toLocaleString("en"), "سطراً"],
              ["28", "مرفقاً موثقاً"],
              ["8", "شاشات"],
            ].map(([v, l]) => (
              <div key={l} className="rounded-2xl border border-white/10 bg-black/20 p-4 text-center">
                <div className="text-2xl font-extrabold text-[#EB8456]">{v}</div>
                <div className="text-xs text-slate-400">{l}</div>
              </div>
            ))}
          </div>
          <div className="mt-5 flex flex-wrap gap-2" dir="ltr">
            {versions.map((v) => (
              <span key={v} className="rounded-lg border border-white/10 bg-white/5 px-2.5 py-1 text-[11px] text-slate-300">{v}</span>
            ))}
          </div>
        </header>

        {/* Steps */}
        <section className="mt-10">
          <h2 className="mb-4 text-2xl font-extrabold">🚀 من الكود إلى APK في 3 خطوات</h2>
          <div className="grid gap-4 md:grid-cols-3">
            {steps.map((s) => (
              <div key={s.n} className="rounded-3xl border border-white/15 bg-[#131C31]/80 p-5">
                <div className="mb-3 flex h-10 w-10 items-center justify-center rounded-full bg-gradient-to-br from-[#EB8456] to-[#7688F8] text-lg font-extrabold">{s.n}</div>
                <div className="text-lg font-bold">{s.title}</div>
                <p className="mt-1 text-sm leading-7 text-slate-400">{s.body}</p>
              </div>
            ))}
          </div>
        </section>

        {/* Screens */}
        <section className="mt-10">
          <h2 className="mb-4 text-2xl font-extrabold">📱 الشاشات الثمانية</h2>
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {screens.map((s) => (
              <div key={s.name} className="rounded-3xl border border-white/15 bg-[#131C31]/80 p-5 transition hover:-translate-y-1 hover:border-[#EB8456]/60">
                <div className="text-3xl">{s.icon}</div>
                <div className="mt-2 font-bold">{s.name}</div>
                <p className="mt-1 text-xs leading-6 text-slate-400">{s.desc}</p>
              </div>
            ))}
          </div>
        </section>

        {/* Explorer */}
        <section id="explorer" className="mt-10 scroll-mt-6">
          <h2 className="mb-4 text-2xl font-extrabold">📂 مستكشف ملفات المستودع</h2>
          <div className="grid gap-4 lg:grid-cols-[320px_1fr]">
            <aside className="max-h-[70vh] overflow-auto rounded-3xl border border-white/15 bg-[#131C31]/80 p-3" dir="ltr">
              {groups.map(([g, idxs]) => (
                <div key={g} className="mb-3">
                  <div className="px-2 py-1 text-[11px] font-bold uppercase tracking-wider text-[#EB8456]">{g}</div>
                  {idxs.map((i) => {
                    const f = projectFiles[i];
                    const active = i === selected;
                    return (
                      <button
                        key={f.path}
                        onClick={() => setSelected(i)}
                        className={`block w-full rounded-xl px-3 py-2 text-left text-xs transition ${active ? "bg-gradient-to-r from-[#EB8456]/30 to-[#7688F8]/30 text-white" : "text-slate-300 hover:bg-white/5"}`}
                      >
                        <div className="truncate font-semibold">{f.path.split("/").pop()}</div>
                        <div className="truncate text-[10px] text-slate-500">{f.path} • {f.lines} lines</div>
                      </button>
                    );
                  })}
                </div>
              ))}
            </aside>

            <div className="overflow-hidden rounded-3xl border border-white/15 bg-[#0a0f1d]">
              <div className="flex flex-wrap items-center gap-2 border-b border-white/10 bg-[#131C31] px-4 py-3">
                <div className="min-w-0 flex-1" dir="ltr">
                  <div className="truncate text-sm font-bold text-[#FFD60A]">### FILE: {file.path}</div>
                  <div className="text-[11px] text-slate-500">{file.lines} lines • {file.content.length.toLocaleString("en")} chars</div>
                </div>
                <button onClick={copy} className="rounded-xl bg-[#7688F8] px-4 py-2 text-xs font-bold text-white hover:brightness-110">{copied ? "✓ تم النسخ" : "نسخ"}</button>
                <button onClick={downloadFile} className="rounded-xl border border-white/20 px-4 py-2 text-xs font-bold hover:bg-white/10">تنزيل</button>
              </div>
              <pre dir="ltr" className="max-h-[70vh] overflow-auto p-4 text-left text-[12px] leading-5 text-slate-200"><code>{file.content}</code></pre>
            </div>
          </div>
        </section>

        {/* Honest note */}
        <section className="mt-10 rounded-3xl border border-amber-400/30 bg-amber-400/5 p-5 text-sm leading-7 text-amber-100">
          <div className="mb-1 font-bold">⚠️ ملاحظة صدق هندسية</div>
          الكود كُتب بدقة وفق إصدارات الأدوات المطلوبة، لكن بيئة التوليد لا تحتوي JDK ولا Android SDK، لذلك <b>لم يُجرَّب البناء فعلياً هنا</b>.
          أول تشغيل لـ GitHub Actions هو الاختبار الحقيقي؛ إن ظهر أي خطأ في سجل البناء أرسله لإصلاحه فوراً.
          كما أن إحداثيات GPS تقريبية للتوجيه ويُنصح بمراجعتها ميدانياً، والعروض المدرجة تحتاج تأكيداً من المؤسسات.
        </section>

        <footer className="mt-10 text-center text-xs text-slate-500">رفيق الطالب SBA • UDL • com.udl.rafiqstudent</footer>
      </div>
    </div>
  );
}
