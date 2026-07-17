import type { Metadata } from "next";
import { Archivo, Big_Shoulders } from "next/font/google";
import "./globals.css";
import { LiveDataProvider } from "@/lib/live-data";
import { Shell } from "@/components/shell";

const archivo = Archivo({
  variable: "--font-archivo",
  subsets: ["latin"],
});

const bigShoulders = Big_Shoulders({
  variable: "--font-big-shoulders",
  subsets: ["latin"],
  weight: ["500", "600", "700", "800"],
});

export const metadata: Metadata = {
  title: "Plant Ops | Real-Time Industrial Operations",
  description:
    "Live station tracking, order progress, throughput analytics and alerts.",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html
      lang="en"
      className={`${archivo.variable} ${bigShoulders.variable} h-full antialiased`}
    >
      <body className="min-h-full">
        <LiveDataProvider>
          <Shell>{children}</Shell>
        </LiveDataProvider>
      </body>
    </html>
  );
}
