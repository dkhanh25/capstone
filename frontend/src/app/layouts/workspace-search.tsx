import { useNavigate } from '@tanstack/react-router'
import { Search } from 'lucide-react'
import { Dialog } from 'radix-ui'
import { useEffect, useState } from 'react'
import { ModalBody, ModalContent } from '@/components/ui/modal'
import { SearchGoals } from '@/features/goals'

export function WorkspaceSearch() {
  const [open, setOpen] = useState(false)
  const navigate = useNavigate()
  useEffect(() => {
    function shortcut(event: KeyboardEvent) {
      if (
        !(event.ctrlKey || event.metaKey) ||
        event.altKey ||
        event.shiftKey ||
        event.key.toLowerCase() !== 'k' ||
        event.defaultPrevented ||
        event.isComposing
      )
        return
      if (document.querySelector('[role="dialog"]')) return
      event.preventDefault()
      setOpen(true)
    }
    window.addEventListener('keydown', shortcut)
    return () => window.removeEventListener('keydown', shortcut)
  }, [])
  return (
    <Dialog.Root open={open} onOpenChange={setOpen}>
      <Dialog.Trigger
        aria-keyshortcuts="Control+k Meta+k"
        className="flex size-11 shrink-0 items-center justify-center gap-2 rounded-lg hover:bg-muted lg:h-10 lg:w-auto lg:border lg:bg-card lg:px-3"
      >
        <Search size={18} aria-hidden />
        <span className="sr-only text-sm text-muted-foreground lg:not-sr-only">Tìm kiếm</span>
        <kbd className="ml-5 hidden rounded border px-1 text-xs lg:inline">Ctrl K</kbd>
      </Dialog.Trigger>
      <ModalContent
        title="Tìm kiếm mục tiêu"
        onOpenAutoFocus={(event) => {
          event.preventDefault()
          ;(event.currentTarget as HTMLElement).querySelector('input')?.focus()
        }}
      >
        <ModalBody>
          <SearchGoals
            inline
            state={undefined}
            choose={(goalId) => {
              setOpen(false)
              void navigate({ to: '/goals', search: { goalId } })
            }}
          />
        </ModalBody>
      </ModalContent>
    </Dialog.Root>
  )
}
