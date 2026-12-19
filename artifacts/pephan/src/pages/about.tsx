import { useT } from "@/hooks/use-language";
import { CN } from "@/theme/cornerNook";
import { PastelAvatar } from "@/components/corner-nook/CornerNookPrimitives";
import { PephanLogoMark } from "@/components/corner-nook/PephanLogoMark";

const DEVELOPER_NAME = "Jeremy S.M Hendrawan";

export default function AboutPage() {
  const t = useT();

  return (
    <div
      className="flex flex-col min-h-full px-5 pb-28 pt-4 space-y-4"
      style={{ background: CN.canvas }}
    >
      {/* Hero App Card: App Name + Version */}
      <div
        className="relative overflow-hidden flex flex-col items-center text-center px-6 py-8 gap-4 rounded-[30px]"
        style={{ background: CN.cardInkBg, color: CN.cardInkFg }}
      >
        <PephanLogoMark size={68} variant="light" />

        <div className="space-y-2.5 flex flex-col items-center">
          <h1
            className="text-[32px] font-extrabold leading-none tracking-[-0.03em]"
            style={{ fontFamily: CN.fontRounded, color: CN.cardInkFg }}
          >
            PEPHAN
          </h1>
          <span
            className="inline-block text-[12px] font-bold px-3.5 py-1.5 rounded-full"
            style={{
              background: "rgba(255,255,255,0.14)",
              color: CN.cardInkFg,
              fontFamily: CN.fontRounded,
            }}
          >
            {t("about_version")}
          </span>
        </div>
      </div>

      {/* Developer Card */}
      <div
        className="rounded-[26px] p-4 flex items-center gap-3.5"
        style={{ background: CN.surface }}
      >
        <PastelAvatar name={DEVELOPER_NAME} id={1} size={46} />
        <div className="min-w-0">
          <p
            className="text-[12px] font-medium"
            style={{ color: CN.secondary, fontFamily: CN.fontBody }}
          >
            {t("about_author_role")}
          </p>
          <p
            className="font-bold text-[16px] truncate mt-0.5"
            style={{ color: CN.ink, fontFamily: CN.fontRounded }}
          >
            {DEVELOPER_NAME}
          </p>
        </div>
      </div>
    </div>
  );
}
