import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, describe, expect, it, vi } from 'vitest';
import MarkPaidControl from './MarkPaidControl';

afterEach(cleanup);

describe('MarkPaidControl', () => {
  it('submits the trimmed reference', () => {
    const onSubmit = vi.fn();
    render(<MarkPaidControl onSubmit={onSubmit} />);

    fireEvent.click(screen.getByRole('button', { name: 'Mark as paid' }));
    fireEvent.change(screen.getByLabelText('Transfer reference'), { target: { value: '  UTR123  ' } });
    fireEvent.click(screen.getByRole('button', { name: 'Confirm' }));

    expect(onSubmit).toHaveBeenCalledWith('UTR123');
  });

  it('cannot be confirmed with a blank reference', () => {
    const onSubmit = vi.fn();
    render(<MarkPaidControl onSubmit={onSubmit} />);

    fireEvent.click(screen.getByRole('button', { name: 'Mark as paid' }));
    fireEvent.change(screen.getByLabelText('Transfer reference'), { target: { value: '   ' } });

    expect(screen.getByRole('button', { name: 'Confirm' }).disabled).toBe(true);
    fireEvent.submit(screen.getByLabelText('Transfer reference').closest('form'));
    expect(onSubmit).not.toHaveBeenCalled();
  });

  it('closes and clears the field on cancel', () => {
    render(<MarkPaidControl onSubmit={() => {}} />);

    fireEvent.click(screen.getByRole('button', { name: 'Mark as paid' }));
    fireEvent.change(screen.getByLabelText('Transfer reference'), { target: { value: 'abc' } });
    fireEvent.click(screen.getByRole('button', { name: 'Cancel' }));
    fireEvent.click(screen.getByRole('button', { name: 'Mark as paid' }));

    expect(screen.getByLabelText('Transfer reference').value).toBe('');
  });
});