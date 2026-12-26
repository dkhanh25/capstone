import { useGetCurrentSession } from '@/api/generated/uc00-accounts'
import { AccountPanel } from './account-panel'

function Header() {
  const { data } = useGetCurrentSession()
  return <header className="justify-end">{data && <AccountPanel session={data} />}</header>
}
export default {
  title: 'Workspace/Account',
  component: Header,
  parameters: { layout: 'fullscreen' },
}
export const Owner = {}
export const Other = { parameters: { mock: { session: 'other' } } }
export const Slow = { parameters: { mock: { delay: 1500 } } }
