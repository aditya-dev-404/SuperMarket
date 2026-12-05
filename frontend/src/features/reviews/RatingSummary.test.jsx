import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import RatingBadge from './RatingBadge';
import RatingSummary from './RatingSummary';

describe('RatingSummary', () => {
  it('shows average, count and the star breakdown', () => {
    const summary = {
      averageRating: 4.67,
      reviewCount: 3,
      breakdown: { 5: 2, 4: 1, 3: 0, 2: 0, 1: 0 },
    };

    render(<RatingSummary summary={summary} />);

    expect(screen.getByText('4.7')).toBeInTheDocument();
    expect(screen.getByText('3 reviews')).toBeInTheDocument();
    expect(screen.getByText('5 star').closest('li')).toHaveTextContent('2');
    expect(screen.getByText('1 star').closest('li')).toHaveTextContent('0');
  });

  it('uses the singular for one review', () => {
    render(
      <RatingSummary
        summary={{ averageRating: 5, reviewCount: 1, breakdown: { 5: 1 } }}
      />,
    );

    expect(screen.getByText('1 review')).toBeInTheDocument();
  });

  it('shows an empty message when there are no reviews', () => {
    render(<RatingSummary summary={{ averageRating: 0, reviewCount: 0, breakdown: {} }} />);

    expect(screen.getByText('No reviews yet.')).toBeInTheDocument();
  });
});

describe('RatingBadge', () => {
  it('shows average and count on a card', () => {
    render(<RatingBadge averageRating={4.25} reviewCount={12} />);

    expect(screen.getByText('4.3')).toBeInTheDocument();
    expect(screen.getByText('(12)')).toBeInTheDocument();
  });

  it('shows "No reviews yet" when the count is zero', () => {
    render(<RatingBadge averageRating={0} reviewCount={0} />);

    expect(screen.getByText('No reviews yet')).toBeInTheDocument();
  });
});
