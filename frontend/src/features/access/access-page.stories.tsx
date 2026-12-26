import { AccessPage } from './access-page'
export default { title: 'UC00/Access', component: AccessPage }
export const Login = { args: { initial: 'login' } }
export const Expired = { args: { initial: 'login', expired: true } }
