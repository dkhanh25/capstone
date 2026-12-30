import { Link } from '@tanstack/react-router'
import {
  BookOpen,
  CalendarDays,
  CircleHelp,
  Ellipsis,
  FolderOpen,
  History,
  ListChecks,
  PanelsTopLeft,
  ScanLine,
  SlidersHorizontal,
  Target,
  X,
} from 'lucide-react'
import { useState } from 'react'
import { env } from '@/app/config'
import {
  Sheet,
  SheetClose,
  SheetContent,
  SheetDescription,
  SheetTitle,
  SheetTrigger,
} from '@/components/ui/sheet'
import { ThisWeek } from '@/features/schedule'
import mark from './eterate-mark.svg'

const primary = [
  ['Hôm nay', PanelsTopLeft, '/today'],
  ['Mục tiêu', Target, '/goals'],
  ['Kế hoạch', ListChecks, '/plan'],
  ['Minh chứng', FolderOpen, '/evidence'],
] as const
const assessment = ['Nhận định', ScanLine, '/assessments'] as const
const enabled = env.VITE_ENABLE_ASSESSMENTS === 'true'
const secondary = [
  ['Lịch rà soát', CalendarDays, '/schedule'],
  ['Bộ tiêu chí', BookOpen, '/criteria'],
  ['Lịch sử', History, '/history'],
  ['Hướng dẫn', CircleHelp, '/guide'],
] as const
type Item = typeof assessment | (typeof primary)[number] | (typeof secondary)[number]
type Props = { pathname: string; goalId?: string; onSettings?: () => void }

function SettingsButton({ onClick }: { onClick: () => void }) {
  return (
    <button
      type="button"
      onClick={onClick}
      className="flex min-h-11 w-full items-center gap-3 rounded-lg px-3.5 text-muted-foreground hover:bg-background"
    >
      <SlidersHorizontal size={17} aria-hidden />
      Cài đặt
    </button>
  )
}

export function BrandMark() {
  return <img src={mark} className="-skew-x-12" alt="" />
}

export function Brand() {
  return (
    <strong className="brand">
      <BrandMark />
      {env.VITE_APP_NAME}
    </strong>
  )
}

function itemLink(
  [name, Icon, path]: Item,
  { pathname, goalId }: Props,
  mobile = false,
  close?: () => void,
) {
  if (path === '/history' && env.VITE_ENABLE_REVIEWS !== 'true') return null
  if (path === '/schedule' && env.VITE_ENABLE_REMINDERS !== 'true') return null
  const scoped = goalId && path !== '/guide'
  return (
    <Link
      key={path}
      onClick={close}
      className={mobile ? 'mobile-tab' : 'rounded-lg hover:bg-background'}
      to={path}
      search={scoped ? { goalId } : {}}
      activeOptions={{ exact: true, includeSearch: false }}
      activeProps={{ 'aria-current': 'page' }}
      aria-current={pathname === path ? 'page' : undefined}
    >
      <Icon aria-hidden />
      {name}
    </Link>
  )
}
export function Sidebar(props: Props) {
  return (
    <aside className="hidden md:flex md:flex-col">
      <Brand />
      <nav aria-label="Không gian" className="sidebar-nav">
        <div className="sidebar-scroll">
          <div className="sidebar-links">
            <small>Không gian</small>
            {[primary[0], primary[2], primary[3]].map((item) => itemLink(item, props))}
            {enabled && itemLink(assessment, props)}
            {itemLink(secondary[2], props)}
            <small>Quản lý</small>
            {[primary[1], secondary[1], secondary[0]].map((item) => itemLink(item, props))}
          </div>
          <ThisWeek goalId={props.goalId} />
        </div>
        <div className="sidebar-footer">
          {props.onSettings && <SettingsButton onClick={props.onSettings} />}
          <Link
            className="sidebar-help"
            to="/guide"
            aria-label={secondary[3][0]}
            title={secondary[3][0]}
          >
            <CircleHelp size={17} aria-hidden />
          </Link>
        </div>
      </nav>
    </aside>
  )
}
export function MobileNav(props: Props) {
  const [open, setOpen] = useState(false)
  const tabs = enabled ? [primary[0], primary[2], primary[3], assessment] : primary
  const extras = enabled ? [primary[1], ...secondary] : secondary
  const moreActive = extras.some(([, , path]) => props.pathname === path)
  return (
    <nav aria-label="Điều hướng chính" className="mobile-bar md:hidden">
      {tabs.map((item) => itemLink(item, props, true))}
      <Sheet open={open} onOpenChange={setOpen}>
        <SheetTrigger className="mobile-tab" data-active={moreActive}>
          <Ellipsis aria-hidden />
          Thêm
        </SheetTrigger>
        <SheetContent
          side="bottom"
          showCloseButton={false}
          className="max-h-[85dvh] overflow-y-auto rounded-t-2xl px-5 pt-3 pb-[max(1.25rem,env(safe-area-inset-bottom))]"
        >
          <div className="flex items-center justify-between">
            <SheetTitle className="text-xl">Thêm</SheetTitle>
            <SheetClose
              aria-label="Đóng menu"
              className="grid size-11 place-items-center rounded-full hover:bg-muted"
            >
              <X size={20} />
            </SheetClose>
          </div>
          <SheetDescription className="sr-only">Các trang khác trong Eterate</SheetDescription>
          <nav aria-label="Trang khác" className="[&>a]:min-h-11">
            {extras.map((item) => itemLink(item, props, false, () => setOpen(false)))}
            {props.onSettings && (
              <SettingsButton
                onClick={() => {
                  setOpen(false)
                  props.onSettings?.()
                }}
              />
            )}
          </nav>
          {open && <ThisWeek goalId={props.goalId} onNavigate={() => setOpen(false)} />}
        </SheetContent>
      </Sheet>
    </nav>
  )
}
