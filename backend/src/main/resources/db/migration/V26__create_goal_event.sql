create index ix_action_transition_action on action_transition (action_id);
create index ix_suggestion_feedback_suggestion on suggestion_feedback (suggestion_id);

create view goal_event (event_id, owner_id, goal_id, kind, occurred_at, resource_id, plan_revision_id, review_id,
                        detail, revision_no, label) as
select id, owner_id, goal_id, 'goal_change', created_at, goal_id, null::uuid, null::uuid, null::text, revision_no,
       title
from goal_revision
union all
select id, owner_id, goal_id, 'goal_change', created_at, goal_id, null, null, event, null, null
from goal_transition
union all
select revision.id, revision.owner_id, link.goal_id, 'evidence', revision.created_at, revision.evidence_id, null, null,
       null, revision.revision_no, revision.title
from evidence_revision revision join goal_evidence link on link.evidence_id = revision.evidence_id
union all
select result.id, result.owner_id, action.goal_id, 'action_result', result.created_at, result.id, null, null, null,
       null, revision.task
from action_result result join action on action.id = result.action_id
    join action_revision revision on revision.id = result.action_revision_id
union all
select transition.id, transition.owner_id, action.goal_id, 'action_transition', transition.created_at, action.id, null,
       null, transition.event, null, revision.task
from action_transition transition join action on action.id = transition.action_id
    join action_revision revision on revision.id = action.current_revision_id
union all
select feedback.id, feedback.owner_id, suggestion.goal_id, 'feedback', feedback.created_at, suggestion.id, null, null,
       feedback.rating, null, null
from suggestion_feedback feedback join suggestion on suggestion.id = feedback.suggestion_id
union all
select id, owner_id, goal_id, 'review', created_at, id, plan_revision_id, id, observation, null, null
from goal_review
union all
select id, owner_id, goal_id, 'plan_revision', created_at, id, id, review_id, null, revision_no, null
from plan_revision
union all
select id, owner_id, goal_id, 'assessment', created_at, id, null, null, null, null, null
from assessment
union all
select dispute.id, dispute.owner_id, assessment.goal_id, 'dispute', dispute.created_at, dispute.id, null, null,
       dispute.review_target, null, null
from assessment_dispute dispute join assessment on assessment.id = dispute.assessment_id;
