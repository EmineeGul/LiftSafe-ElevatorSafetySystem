import { createServer } from 'vite'
import { mkdtemp, rm } from 'node:fs/promises'
import { join } from 'node:path'

const cacheDir = await mkdtemp(join(process.env.PDD_IZOLE_TEMP, 'liftsafe-vite-'))
let server
try {
  const target = 'http://127.0.0.1:' + Number(process.argv[2])
  server = await createServer({
    cacheDir,
    define: { 'import.meta.env.VITE_LIFTSAFE_API_URL': JSON.stringify('/') },
    server: {
      host: '127.0.0.1', port: 5176, strictPort: true,
      proxy: { '/api': { target, changeOrigin: true,
        configure(proxy) {
          proxy.on('proxyReq', req => req.setHeader('origin', target))
        }
      } }
    }
  })
  await server.listen()
  console.log('VITE_READY')
  process.stdin.resume()
  await new Promise(resolve => process.stdin.on('end', resolve))
} finally {
  await server?.close()
  await rm(cacheDir, { recursive: true, force: true })
}
