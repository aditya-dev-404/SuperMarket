export const TITLE_MAX = 100;
export const COMMENT_MAX = 2000;
export const REVIEWS_PAGE_SIZE = 10;
export const STARS = [1, 2, 3, 4, 5];

export const RATING_LABELS = {
  1: 'Poor',
  2: 'Fair',
  3: 'Good',
  4: 'Very good',
  5: 'Excellent',
};

const dateFormatter = new Intl.DateTimeFormat('en-IN', { dateStyle: 'medium' });

export function formatReviewDate(isoString) {
  if (!isoString) return '';
  const date = new Date(isoString);
  return Number.isNaN(date.getTime()) ? '' : dateFormatter.format(date);
}

export function reviewErrorMessage(error) {
  return error?.message || 'Something went wrong. Please try again.';
}
