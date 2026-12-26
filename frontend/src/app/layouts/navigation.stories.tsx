import { MobileNav } from './navigation'
export default {
  title: 'Workspace/Mobile navigation',
  component: MobileNav,
  parameters: { layout: 'fullscreen' },
}
export const Plan = { args: { pathname: '/plan', goalId: 'g1' } }
export const Criteria = { args: { pathname: '/criteria', goalId: 'g1' } }
