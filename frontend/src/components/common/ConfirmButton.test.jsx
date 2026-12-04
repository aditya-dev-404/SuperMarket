import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, describe, expect, it, vi } from 'vitest';
import ConfirmButton from './ConfirmButton';

afterEach(cleanup);

describe('ConfirmButton', () => {
  it('needs a second click before it confirms', () => {
    const onConfirm = vi.fn();
    render(<ConfirmButton label="Create payout" confirmLabel="Confirm 100" onConfirm={onConfirm} />);

    fireEvent.click(screen.getByRole('button', { name: 'Create payout' }));
    expect(onConfirm).not.toHaveBeenCalled();

    fireEvent.click(screen.getByRole('button', { name: 'Confirm 100' }));
    expect(onConfirm).toHaveBeenCalledTimes(1);
    expect(screen.getByRole('button', { name: 'Create payout' })).toBeTruthy();
  });

  it('goes back without confirming when cancelled', () => {
    const onConfirm = vi.fn();
    render(<ConfirmButton label="Create payout" onConfirm={onConfirm} />);

    fireEvent.click(screen.getByRole('button', { name: 'Create payout' }));
    fireEvent.click(screen.getByRole('button', { name: 'Cancel' }));

    expect(onConfirm).not.toHaveBeenCalled();
    expect(screen.getByRole('button', { name: 'Create payout' })).toBeTruthy();
  });

  it('is disabled while the action is pending', () => {
    render(<ConfirmButton label="Create payout" onConfirm={() => {}} pending />);

    expect(screen.getByRole('button', { name: 'Working...' }).disabled).toBe(true);
  });
});