import StarRating from './StarRating';

/** Compact rating line for product cards: stars, average and review count. */
export default function RatingBadge({ averageRating = 0, reviewCount = 0 }) {
  if (!reviewCount) {
    return <p className="text-xs text-gray-400">No reviews yet</p>;
  }

  return (
    <p className="flex items-center gap-1.5 text-xs text-gray-600">
      <StarRating value={averageRating} sizeClass="text-xs" />
      <span className="font-medium text-gray-800">{Number(averageRating).toFixed(1)}</span>
      <span>({reviewCount})</span>
    </p>
  );
}
