import { cva, type VariantProps } from 'class-variance-authority'
import type { HTMLAttributes } from 'react'
import { cn } from '@/shared/lib/cn'

const badgeVariants = cva('status-badge', {
  variants: {
    variant: {
      neutral: 'status-badge--neutral',
      available: 'status-badge--available',
      pending: 'status-badge--pending',
      confirmed: 'status-badge--confirmed',
      unavailable: 'status-badge--unavailable',
    },
  },
  defaultVariants: { variant: 'neutral' },
})

export interface BadgeProps
  extends HTMLAttributes<HTMLSpanElement>,
    VariantProps<typeof badgeVariants> {}

export function Badge({ className, variant, ...props }: BadgeProps) {
  return (
    <span
      className={cn(badgeVariants({ className, variant }))}
      {...props}
    />
  )
}
