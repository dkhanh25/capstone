import { scenarios } from '../../../../contracts/uc05-progress/fixture.json'
import { SuggestionFeedback } from './suggestion-feedback'

const example = scenarios.feedback.response.body
export default {
  title: 'Features/Suggestion feedback',
  component: SuggestionFeedback,
  args: { id: example.suggestionId, version: example.suggestionVersionId },
}
export const NewFeedback = {}
export const Retry = { parameters: { mock: { failure: '503' } } }
