import type { Metadata, Viewport } from "next";

import "./globals.css";

export const metadata: Metadata = {
  title: "Fade",
  description: "Save, point at and pass on knowledge from anywhere.",
};

// <meta name="viewport" content="width=device-width, initial-scale=1">: without it phones
// render the page as a 980px-wide desktop page, zoomed out.
export const viewport: Viewport = {
  width: "device-width",
  initialScale: 1,
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  );
}
