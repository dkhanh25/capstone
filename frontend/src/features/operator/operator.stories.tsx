import { OperatorPage } from './operator-page'
export default { title: 'Features/Catalog operations', component: OperatorPage }
export const Operator = { parameters: { mock: { role: 'operator' } } }
export const Denied = { parameters: { mock: { role: 'learner' } } }
