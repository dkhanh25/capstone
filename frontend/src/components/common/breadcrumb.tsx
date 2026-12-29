import type { ReactNode } from 'react'

export function Breadcrumb({ parent, current }: { parent: ReactNode; current: string }) {
  return (
    <nav aria-label="Đường dẫn">
      <ol className="flex min-w-0 flex-wrap items-center gap-x-2 text-[13px] leading-[19px] tracking-[-0.2px]">
        <li className="min-w-0 font-medium text-muted-foreground [&_a]:inline-flex [&_a]:min-h-10 [&_a]:items-center [&_a]:rounded [&_a]:p-0 [&_a]:mb-0 [&_a]:underline-offset-4 [&_a]:transition-colors [&_a]:duration-150 [&_a:hover]:text-ring [&_a:hover]:underline [&_a:focus-visible]:text-ring [&_a:focus-visible]:outline-2 [&_a:focus-visible]:outline-offset-2 [&_a:focus-visible]:outline-ring">
          {parent}
        </li>
        <li aria-hidden className="text-muted-foreground">
          /
        </li>
        <li aria-current="page" className="min-w-0 font-semibold text-foreground">
          {current}
        </li>
      </ol>
    </nav>
  )
}
