import { Slot } from '@radix-ui/react-slot'
import { cva, type VariantProps } from 'class-variance-authority'
import {
  forwardRef,
  type ButtonHTMLAttributes,
} from 'react'
import { cn } from '@/shared/lib/cn'

const buttonVariants = cva(
  'button inline-flex items-center justify-center gap-2 whitespace-nowrap font-semibold transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-red-300 focus-visible:ring-offset-2 focus-visible:ring-offset-[#11100f] disabled:pointer-events-none disabled:opacity-45',
  {
    variants: {
      variant: {
        default: 'button--primary',
        secondary: 'button--secondary',
        outline: 'button--outline',
        ghost: 'button--ghost',
        danger: 'button--danger',
      },
      size: {
        default: 'button--md',
        small: 'button--sm',
        icon: 'button--icon',
      },
    },
    defaultVariants: {
      variant: 'default',
      size: 'default',
    },
  },
)

export interface ButtonProps
  extends ButtonHTMLAttributes<HTMLButtonElement>,
    VariantProps<typeof buttonVariants> {
  asChild?: boolean
}

export const Button = forwardRef<HTMLButtonElement, ButtonProps>(
  (
    { asChild = false, className, size, variant, ...props },
    ref,
  ) => {
    const Component = asChild ? Slot : 'button'
    return (
      <Component
        className={cn(buttonVariants({ className, size, variant }))}
        ref={ref}
        {...props}
      />
    )
  },
)
Button.displayName = 'Button'
