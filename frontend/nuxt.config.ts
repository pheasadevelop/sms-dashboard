export default defineNuxtConfig({
  devtools: { enabled: true },
  modules: ['@nuxtjs/tailwindcss'],
  css: ['~/assets/css/tailwind.css'],
  runtimeConfig: {
    public: {
      apiBase: '/api'
    }
  },
  devServer: { port: 3000 },
  routeRules: {
    '/api/**': {
      proxy: 'http://localhost:8080/api/**'
    }
  },
  compatibilityDate: '2025-01-01'
})
