import {
  ArrowDown,
  ArrowRight,
  BookOpen,
  Check,
  FolderOpen,
  ListChecks,
  Target,
} from 'lucide-react'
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

function Example({ index }: { index: number }) {
  return (
    <div
      aria-hidden
      className="my-7 flex items-center justify-between gap-1 font-mono text-lg sm:my-10 sm:text-2xl"
    >
      {[0, 1, 2, 3, 4, 5, 6].map((n) => {
        const edge = n === 0 || n === 6
        const checked = index >= 2 && [0, 1, 5].includes(n)
        const focus = index === 3 && n === 6
        const marker = focus
          ? 'bg-ring text-white'
          : checked
            ? 'bg-primary text-white'
            : edge
              ? 'border-2 border-dashed border-ring text-ring'
              : 'bg-white'
        return (
          <span
            key={n}
            className={`relative grid aspect-square w-[12%] place-items-center rounded-full ${marker}`}
          >
            {n}
            {checked && <Check size={16} className="absolute -top-5 text-foreground" />}
          </span>
        )
      })}
    </div>
  )
}

export function Guide({ signedIn = false }: { signedIn?: boolean }) {
  const start = signedIn ? '/goals' : '/login?mode=register'
  const action = signedIn ? 'Vào mục tiêu' : 'Tạo tài khoản'
  const cta = (
    <Button asChild className="h-12 rounded-full px-6 text-base">
      <a href={start}>
        {action}
        <ArrowRight aria-hidden />
      </a>
    </Button>
  )
  return (
    <div className="mx-auto max-w-6xl px-5 sm:px-10">
      <header className="h-auto border-b px-0 py-1">
        <Brand />
        <a
          className="flex min-h-11 items-center gap-2 font-semibold hover:underline"
          href={signedIn ? '/today' : '/login'}
        >
          {signedIn ? 'Vào ứng dụng' : 'Đăng nhập'}
          <ArrowRight size={16} aria-hidden />
        </a>
      </header>
      <main className="max-w-none p-0">
        <div className="grid min-h-[72svh] content-center justify-items-center gap-7 py-16 text-center">
          <h1 className="max-w-[19ch] text-balance text-[clamp(2.25rem,7vw,5.25rem)] leading-[1.12]">
            Từ bài đã làm đến <span className="text-ring">bước luyện tập tiếp theo.</span>
          </h1>
          <p className="max-w-xl text-pretty text-base leading-relaxed text-muted-foreground sm:text-xl">
            Đặt mục tiêu, đối chiếu bài làm với tiêu chí và chọn việc cần luyện trong buổi tới.
          </p>
          <div className="flex flex-wrap items-center justify-center gap-x-7 gap-y-3">
            {cta}
            <a
              href="#example"
              className="flex min-h-11 items-center gap-2 font-semibold hover:underline"
            >
              Xem ví dụ <ArrowDown aria-hidden size={18} />
            </a>
          </div>
        </div>
        <section id="example" aria-label="Hướng dẫn sử dụng">
          <nav aria-label="Các bước" className="grid grid-cols-4 gap-1 border-y py-3">
            {steps.map(({ name, icon: Icon }, i) => (
              <a
                key={name}
                href={`#step-${i + 1}`}
                className="m-0 flex min-h-12 flex-col items-center justify-center gap-2 rounded-lg px-0 text-center text-[11px] font-semibold hover:bg-muted sm:flex-row sm:text-base"
              >
                <Icon size={18} aria-hidden />
                {name}
              </a>
            ))}
          </nav>
          {steps.map((step, i) => (
            <article
              key={step.name}
              id={`step-${i + 1}`}
              className="grid min-h-[74svh] content-center items-center gap-8 border-b py-14 md:grid-cols-2 md:gap-12 lg:gap-20"
            >
              <div className="grid gap-5">
                <p className="flex items-center gap-3 font-semibold text-ring">
                  <span className="font-mono">0{i + 1} / 04</span> · {step.name}
                </p>
                <h2 className="max-w-[17ch] text-balance text-3xl leading-tight sm:text-5xl">
                  {step.title}
                </h2>
                <p className="max-w-md text-base leading-relaxed text-muted-foreground sm:text-lg">
                  {step.instruction}
                </p>
              </div>
              <div className="min-w-0 rounded-3xl bg-muted p-5 sm:p-9">
                <p className="mb-4 text-xs font-semibold uppercase tracking-widest text-muted-foreground">
                  Ví dụ · Kiểm thử giá trị biên
                </p>
                <h3 className="text-xl font-semibold tracking-tight sm:text-2xl">{step.example}</h3>
                <Example index={i} />
                <p className="text-base leading-relaxed">{step.detail}</p>
              </div>
            </article>
          ))}
          <div className="grid justify-items-center gap-6 py-20 text-center">
            <h2 className="text-3xl sm:text-4xl">Bạn muốn luyện kỹ năng nào?</h2>
            {cta}
          </div>
        </section>
      </main>
    </div>
  )
}
