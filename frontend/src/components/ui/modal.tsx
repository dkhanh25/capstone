import { X } from 'lucide-react'
import { Dialog } from 'radix-ui'
import type { ComponentProps, ReactNode } from 'react'
import { cn } from '@/lib/utils'

/** Centered on wide screens. On phones a form fills the screen and a short choice sits at the bottom. */
export function ModalContent({
  title,
  description,
  phone = 'full',
  focusField = true,
  className,
  children,
  onOpenAutoFocus,
  ...props
}: {
  title: string
  description?: ReactNode
  phone?: 'full' | 'bottom'
  focusField?: boolean
} & Omit<ComponentProps<typeof Dialog.Content>, 'title'>) {
  return (
    <Dialog.Portal>
      <Dialog.Overlay className="fixed inset-0 z-50 bg-black/45" />
      <Dialog.Content
        data-slot="modal"
        {...(description ? {} : { 'aria-describedby': undefined })}
        className={cn(
          'fixed inset-0 z-50 m-auto flex h-fit max-h-[min(88dvh,54rem)] w-[calc(100%-2rem)] max-w-xl flex-col overflow-hidden rounded-2xl border bg-background shadow-2xl [overflow-wrap:anywhere]',
          phone === 'full'
            ? 'max-sm:h-dvh max-sm:max-h-none max-sm:w-full max-sm:rounded-none max-sm:border-0'
            : 'max-sm:mb-0 max-sm:max-h-[85dvh] max-sm:w-full max-sm:rounded-b-none',
          className,
        )}
        onOpenAutoFocus={(event) => {
          onOpenAutoFocus?.(event)
          // Start typing right away. Without a form, the close button keeps the focus.
          const content = event.currentTarget as HTMLElement
          const field = content.querySelector<HTMLElement>(
            'form :is(input, select, textarea):not(:disabled)',
          )
          if (!focusField || !field || event.defaultPrevented) return
          event.preventDefault()
          field.focus()
        }}
        {...props}
      >
        <div className="flex items-start justify-between gap-4 px-6 pt-5 pb-4">
          <div className="grid min-w-0 gap-1">
            <Dialog.Title asChild>
              <h2>{title}</h2>
            </Dialog.Title>
            {description && (
              <Dialog.Description className="text-muted-foreground">
                {description}
              </Dialog.Description>
            )}
          </div>
          <Dialog.Close
            aria-label="Đóng"
            className="-mt-1.5 -mr-3 grid size-11 shrink-0 place-items-center rounded-lg text-muted-foreground hover:bg-muted hover:text-foreground"
          >
            <X aria-hidden size={20} />
          </Dialog.Close>
        </div>
        {children}
      </Dialog.Content>
    </Dialog.Portal>
  )
}
export function ModalBody({ className, ...props }: ComponentProps<'div'>) {
  return (
    <div
      data-slot="modal-body"
      className={cn(
        'grid min-h-0 flex-1 content-start gap-5 overflow-y-auto px-6 pt-1 pb-6',
        className,
      )}
      {...props}
    />
  )
}
export function ModalFooter({ className, ...props }: ComponentProps<'div'>) {
  return (
    <div
      className={cn(
        'flex flex-wrap justify-end gap-2 border-t bg-card px-6 py-4 pb-[max(1rem,env(safe-area-inset-bottom))]',
        className,
      )}
      {...props}
    />
  )
}
