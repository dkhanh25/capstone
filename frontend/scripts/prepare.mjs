import { execFileSync } from 'node:child_process'
import { existsSync } from 'node:fs'
import husky from 'husky'

if (!process.env.CI && existsSync('../.git')) {
  process.chdir('..')
  let hooks = ''
  try {
    hooks = execFileSync('git', ['config', '--get', 'core.hooksPath'], { encoding: 'utf8' }).trim()
  } catch {}
  if (!hooks || hooks === 'frontend/.husky/_') console.log(husky('frontend/.husky'))
  else console.warn('Keeping existing Git hooks at', hooks)
}
