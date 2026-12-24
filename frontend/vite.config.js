
import react from "@vitejs/plugin-react";
import { defineConfig } from "vite";
import { VitePWA } from "vite-plugin-pwa";

export default defineConfig({
    devtools: {
        // Enable DevTools only during development
        apply: "serve",
    },

    plugins: [
        react(),

        VitePWA({
            registerType: "autoUpdate",

            includeAssets: [
                "favicon.ico",
                "apple-touch-icon.png",
            ],

            manifest: {
                name: "VYLUX Billing",
                short_name: "VYLUX",
                description: "VYLUX Business Billing and Management",

                theme_color: "#ffffff",
                background_color: "#ffffff",

                display: "standalone",
                orientation: "any",

                icons: [
                    {
                        src: "/pwa-192x192.png",
                        sizes: "192x192",
                        type: "image/png",
                    },
                    {
                        src: "/pwa-512x512.png",
                        sizes: "512x512",
                        type: "image/png",
                    },
                    {
                        src: "/pwa-512x512.png",
                        sizes: "512x512",
                        type: "image/png",
                        purpose: "any maskable",
                    },
                ],
            },
        }),
    ],
});
