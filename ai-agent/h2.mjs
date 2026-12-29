import { readFile, writeFile } from 'node:fs/promises'
import { transformWithOxc } from 'vite'
import { createElement } from 'react'
import { renderToStaticMarkup } from 'react-dom/server'

const src = await readFile('table.jsx', 'utf8')
const { code } = await transformWithOxc(src, 'table.jsx', { jsx: { runtime: 'automatic' } })
await writeFile('Table.mjs', code)
const { default: Table } = await import('./Table.mjs')
const [day, delta, expected] = process.argv.slice(2)
const html = renderToStaticMarkup(createElement(Table, {
  tarih: new Date(day + 'T12:00:00'),
  kayitlar: [{ kod: 'H2', gun: Number(delta), durum: 'Test' }]
}))
const row = html.match(/<tr><th scope="row">H2<\/th>(.*?)<\/tr>/s)[1]
const actual = [...row.matchAll(/<td>(.*?)<\/td>/gs)][3][1]
console.log(JSON.stringify({ actual, expected }))
if (actual !== expected) process.exitCode = 2
