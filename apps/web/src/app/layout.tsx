import type { Metadata } from "next";

export const metadata: Metadata = {
  title: "Fade",
  description: "Save, point at and pass on knowledge from anywhere.",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  );
}
