import { preview } from 'vite'

const server = await preview({
  configFile: false,
  appType: 'mpa',
  build: { outDir: 'dist/client' },
  preview: {
    host: '127.0.0.1',
    port: 4173,
    strictPort: true,
    proxy: {
      '/api/v1': { target: process.env.API_TARGET ?? 'http://127.0.0.1:8080', changeOrigin: true },
    },
  },
  plugins: [
    {
      name: 'spa-rewrite',
      configurePreviewServer(server) {
        server.middlewares.use((req, res, next) => {
          if (req.headers.accept?.includes('text/html') && !req.url?.startsWith('/api/'))
            req.url = '/_shell.html'
          else if (req.url?.startsWith('/assets/'))
            res.setHeader('Cache-Control', 'public, max-age=31536000, immutable')
          next()
        })
      },
    },
  ],
})
server.printUrls()
