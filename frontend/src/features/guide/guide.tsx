import {
  ArrowLeft,
  ArrowRight,
  BookOpen,
  Check,
  FolderOpen,
  ListChecks,
  Target,
} from 'lucide-react'
import { useState } from 'react'
import { Brand } from '@/app/layouts/navigation'
import { Button } from '@/components/ui'

const steps = [
  {
    name: 'Mục tiêu',
    icon: Target,
    title: 'Chọn một kỹ năng để luyện',
    instruction:
      'Trong Mục tiêu, chọn “Tạo mục tiêu”. Ghi rõ việc bạn muốn làm được và thời gian có thể dành cho mỗi lần luyện.',
    example: 'Viết ca kiểm thử cho giá trị biên',
    detail: 'Mỗi lần 15 phút. Hàm cần kiểm tra chỉ chấp nhận số nguyên từ 1 đến 5.',
  },
  {
    name: 'Tiêu chí',
    icon: BookOpen,
    title: 'Xác định thế nào là đạt',
    instruction:
      'Chọn “Xem bộ tiêu chí” trong mục tiêu. Tìm tiêu chí phù hợp, bấm “Gắn vào mục tiêu” rồi “Xác nhận”.',
    example: 'Kiểm tra cả hai đầu của khoảng',
    detail: 'Hàm phải nhận 1 và 5, đồng thời từ chối 0 và 6. Đây là bốn trường hợp cần kiểm tra.',
  },
  {
    name: 'Minh chứng',
    icon: FolderOpen,
    title: 'Ghi lại phần đã làm',
    instruction:
      'Vào Minh chứng, chọn “Thêm minh chứng” và ghi lại bài làm hoặc kết quả thực tế. So sánh với tiêu chí đã chọn.',
    example: 'Đã thử 0, 1 và 5',
    detail: 'Cả ba ca đều cho kết quả đúng. Vẫn chưa có ca kiểm tra khi đầu vào lớn hơn 5.',
  },
  {
    name: 'Kế hoạch',
    icon: ListChecks,
    title: 'Chọn bước luyện tập tiếp theo',
    instruction:
      'Trong Kế hoạch, chọn “Thêm bước thủ công”. Ghi việc cần làm, kết quả mong đợi và điều kiện hoàn thành rồi bấm “Thêm vào kế hoạch”.',
    example: 'Thêm ca kiểm thử với số 6',
    detail: 'Trong 15 phút, viết và chạy ca kiểm thử để xác nhận hàm từ chối số 6.',
  },
] as const

export function Guide({ signedIn = false }: { signedIn?: boolean }) {
  const [index, setIndex] = useState(0)
  const step = steps[index] ?? steps[0]
  const last = index === steps.length - 1
  const start = signedIn ? '/goals' : '/login?mode=register'
  const action = signedIn ? 'Vào mục tiêu' : 'Tạo tài khoản'
  return (
    <div className="mx-auto max-w-6xl px-5 sm:px-9">
      <header className="h-auto px-0 py-1">
        <Brand />
        <a
          className="flex min-h-11 items-center gap-2 font-semibold hover:underline"
          href={signedIn ? '/goals' : '/login'}
        >
          {signedIn ? 'Vào ứng dụng' : 'Đăng nhập'}
          <ArrowRight size={16} aria-hidden />
        </a>
      </header>
      <main className="grid max-w-none items-center gap-8 px-0 py-8 sm:py-14 lg:min-h-[78dvh] lg:grid-cols-[1fr_1.05fr] lg:gap-16">
        <div className="grid justify-items-start gap-5">
          <h1 className="max-w-[16ch] text-balance text-[clamp(2.1rem,5vw,3.8rem)] leading-[1.12]">
            Từ bài đã làm đến <span className="text-ring">bước luyện tập tiếp theo.</span>
          </h1>
          <p className="max-w-md text-base leading-relaxed text-muted-foreground sm:text-lg">
            Eterate giúp bạn đặt mục tiêu học tập, đối chiếu bài làm với tiêu chí và lên kế hoạch
            cho phần còn thiếu.
          </p>
          <div className="flex flex-wrap items-center gap-x-5 gap-y-2">
            <Button asChild className="h-11 px-5">
              <a href={start}>
                {action}
                <ArrowRight aria-hidden />
              </a>
            </Button>
            <a
              href="#example"
              className="grid min-h-11 items-center font-semibold underline underline-offset-4 lg:hidden"
            >
              Xem ví dụ
            </a>
          </div>
        </div>
        <section
          id="example"
          aria-label="Hướng dẫn sử dụng"
          className="min-w-0 scroll-mt-4 overflow-hidden rounded-2xl border bg-card shadow-sm"
        >
          <div className="flex items-center justify-between border-b bg-secondary px-4 py-4 sm:px-7">
            <strong>Ví dụ · Kiểm thử phần mềm</strong>
            <span className="font-mono text-xs text-muted-foreground">0{index + 1} / 04</span>
          </div>
          <div className="grid gap-5 p-4 sm:gap-6 sm:p-7">
            <div className="grid grid-cols-4 gap-1">
              {steps.map(({ name, icon: Icon }, i) => (
                <button
                  type="button"
                  key={name}
                  aria-current={index === i ? 'step' : undefined}
                  className="grid min-h-16 content-center justify-items-center gap-2 rounded-lg text-xs font-medium text-muted-foreground hover:bg-muted aria-[current=step]:bg-[#fff0e7] aria-[current=step]:font-semibold aria-[current=step]:text-ring"
                  onClick={() => setIndex(i)}
                >
                  <Icon size={20} aria-hidden />
                  {name}
                </button>
              ))}
            </div>
            <div aria-live="polite" aria-atomic="true" className="grid gap-4">
              <div className="grid gap-2">
                <h2 className="text-xl sm:text-2xl">{step.title}</h2>
                <p className="leading-relaxed text-muted-foreground">{step.instruction}</p>
              </div>
              <div className="grid gap-2 rounded-xl border bg-background p-4">
                <strong className="text-base">{step.example}</strong>
                <p className="leading-relaxed">{step.detail}</p>
                <ol aria-label="Các giá trị thử" className="mt-2 grid grid-cols-4 gap-2">
                  {[0, 1, 5, 6].map((n) => {
                    const done = index >= 2 && n !== 6
                    return (
                      <li
                        key={n}
                        className={`flex flex-col items-center rounded-md border py-2 font-mono text-base ${done ? 'border-[#b8d2bf] bg-[#e6f1e9] text-[#235635]' : index >= 2 ? 'border-dashed border-ring bg-[#fff0e7] text-ring' : 'bg-card'}`}
                      >
                        {n}
                        <span className="flex items-center gap-0.5 font-sans text-[11px]">
                          {done ? (
                            <>
                              <Check aria-hidden size={12} />
                              Đã thử
                            </>
                          ) : index >= 2 ? (
                            'Cần thử'
                          ) : n === 0 || n === 6 ? (
                            'Từ chối'
                          ) : (
                            'Nhận'
                          )}
                        </span>
                      </li>
                    )
                  })}
                </ol>
              </div>
            </div>
            <div className="flex flex-wrap items-center justify-between gap-2">
              <Button
                type="button"
                variant="ghost"
                className="h-11 px-2"
                disabled={!index}
                onClick={() => setIndex(index - 1)}
              >
                <ArrowLeft aria-hidden />
                Quay lại
              </Button>
              {last ? (
                <Button asChild className="h-11">
                  <a href={start}>
                    {action}
                    <ArrowRight aria-hidden />
                  </a>
                </Button>
              ) : (
                <Button className="h-11" type="button" onClick={() => setIndex(index + 1)}>
                  Tiếp theo
                  <ArrowRight aria-hidden />
                </Button>
              )}
            </div>
          </div>
        </section>
      </main>
    </div>
  )
}
