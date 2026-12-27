import { createFileRoute } from '@tanstack/react-router'
import { DeletionPage } from '@/features/privacy'
export const Route = createFileRoute('/deletion-status')({ component: DeletionPage })
