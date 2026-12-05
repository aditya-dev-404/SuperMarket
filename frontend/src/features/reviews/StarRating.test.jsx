import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import StarRating from './StarRating';

describe('StarRating', () => {
  it('describes the rating for screen readers', () => {
    render(<StarRating value={4.3} />);

    expect(screen.getByRole('img', { name: '4.3 out of 5 stars' })).toBeInTheDocument();
  });

  it('fills the stars in proportion to the value', () => {
    render(<StarRating value={2.5} />);

    const filled = screen.getByRole('img').querySelector('span.absolute');
    expect(filled).toHaveStyle({ width: '50%' });
  });

  it('clamps values outside 0 to 5', () => {
    const { rerender } = render(<StarRating value={9} />);
    expect(screen.getByRole('img', { name: '5.0 out of 5 stars' })).toBeInTheDocument();

    rerender(<StarRating value={-3} />);
    expect(screen.getByRole('img', { name: '0.0 out of 5 stars' })).toBeInTheDocument();
  });
});
