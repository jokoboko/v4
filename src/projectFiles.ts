import workflow from "../.github/workflows/build-apk.yml?raw";

// All Android project sources are loaded as raw text so they can be browsed,
// copied and downloaded (as a ZIP) straight from this page.
const globbed = import.meta.glob<string>(
  [
    "/app/**/*.{kt,kts,xml}",
    "/settings.gradle.kts",
    "/build.gradle.kts",
    "/gradle.properties",
  ],
  { query: "?raw", import: "default", eager: true },
);

export interface ProjectFile {
  path: string;
  content: string;
  lines: number;
  group: string;
}

const ORDER = [
  ".github/workflows/build-apk.yml",
  "settings.gradle.kts",
  "build.gradle.kts",
  "gradle.properties",
  "app/build.gradle.kts",
  "app/src/main/AndroidManifest.xml",
  "app/src/main/res/xml/file_paths.xml",
  "app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml",
  "app/src/main/res/drawable/ic_launcher_foreground.xml",
  "app/src/main/res/values/strings.xml",
  "app/src/main/java/com/udl/rafiqstudent/data/ModelsAndDataset.kt",
  "app/src/main/java/com/udl/rafiqstudent/domain/EnginesAndExport.kt",
  "app/src/main/java/com/udl/rafiqstudent/ui/theme/ThemeAndComponents.kt",
  "app/src/main/java/com/udl/rafiqstudent/ui/screens/ScreensPart1.kt",
  "app/src/main/java/com/udl/rafiqstudent/ui/screens/ScreensPart2.kt",
  "app/src/main/java/com/udl/rafiqstudent/MainActivity.kt",
];

function groupOf(path: string): string {
  if (path.startsWith(".github")) return "CI / GitHub Actions";
  if (path.includes("/res/")) return "Resources";
  if (path.endsWith(".kt")) return "Kotlin sources";
  return "Gradle & manifest";
}

const raw: Record<string, string> = { ".github/workflows/build-apk.yml": workflow };
for (const [k, v] of Object.entries(globbed)) raw[k.replace(/^\//, "")] = v;

export const projectFiles: ProjectFile[] = Object.keys(raw)
  .sort((a, b) => {
    const ia = ORDER.indexOf(a);
    const ib = ORDER.indexOf(b);
    return (ia === -1 ? 999 : ia) - (ib === -1 ? 999 : ib) || a.localeCompare(b);
  })
  .map((path) => ({
    path,
    content: raw[path],
    lines: raw[path].split("\n").length,
    group: groupOf(path),
  }));
