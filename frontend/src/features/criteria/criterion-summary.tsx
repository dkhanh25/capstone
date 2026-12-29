import { ArrowRight } from 'lucide-react'
import { useGetCurrentSession } from '@/api/generated/uc00-accounts'
import { env } from '@/app/config'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { usePublishedCatalog } from './catalog'

type Props = {
  goalId: string
  version: string
  assessmentId: string
  create?: () => void
  browse: () => void
}
export function CriterionSummary({ goalId, version, assessmentId, create, browse }: Props) {
  const query = usePublishedCatalog()
  const session = useGetCurrentSession()
  const row = query.data?.find((c) => c.criterionVersionId === version)
  if (query.isPending) return <LoadingState />
  if (query.isError) return <ErrorState retry={() => void query.refetch()} />
  const back = `/assessments?${new URLSearchParams({ goalId, criterionVersionId: version, assessmentId })}`
  return (
    <div className="grid gap-4 md:gap-6">
      {create && (
        <Button className="h-11 w-full max-w-[330px]" variant="outline" onClick={create}>
          Tạo tiêu chí cá nhân
        </Button>
      )}
      <div className="goals">
        <div className="panel grid gap-5">
          {row ? (
            <>
              <p>
                <span className="mr-2 rounded bg-muted px-2 py-1 text-xs">
                  ● Bản {row.versionLabel}
                </span>
                {row.code}
              </p>
              <h2>{row.content.title}</h2>
              <p className="leading-relaxed">{row.content.goalContext}</p>
            </>
          ) : (
            <p>Phiên bản tiêu chí không còn trong bộ chung.</p>
          )}
          <Button asChild variant="ghost">
            <a href={back}>
              Xem nhận định của tôi <ArrowRight />
            </a>
          </Button>
        </div>
        {row && (
          <div className="panel grid gap-5">
            {row.content.conditions.map((r) => (
              <div key={r.ref}>
                <strong>
                  {r.ref} · {r.title}
                </strong>
                <p className="mt-2 leading-relaxed text-muted-foreground">{r.text}</p>
              </div>
            ))}
            {env.VITE_ENABLE_OPERATOR === 'true' && session.data?.roles.includes('operator') && (
              <Button variant="ghost" asChild>
                <a href="/catalog?review=true">
                  Xem luồng vận hành <ArrowRight />
                </a>
              </Button>
            )}
          </div>
        )}
      </div>
      <Button variant="link" className="justify-self-start" onClick={browse}>
        Xem toàn bộ tiêu chí
      </Button>
    </div>
  )
}
