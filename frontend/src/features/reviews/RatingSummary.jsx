import StarRating from './StarRating';
import { STARS } from './reviewUi';

/** Average, count and the 5-to-1 star breakdown bars of a product. */
export default function RatingSummary({ summary }) {
  const { averageRating = 0, reviewCount = 0, breakdown = {} } = summary ?? {};

  if (!reviewCount) {
    return <p className="text-sm text-gray-500">No reviews yet.</p>;
  }

  return (
    <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:gap-8">
      <div className="flex flex-col items-start gap-1">
        <p className="text-4xl font-semibold text-gray-900">{Number(averageRating).toFixed(1)}</p>
        <StarRating value={averageRating} sizeClass="text-lg" />
        <p className="text-sm text-gray-600">
          {reviewCount} {reviewCount === 1 ? 'review' : 'reviews'}
        </p>
      </div>

      <ul className="flex w-full max-w-sm flex-col gap-1.5">
        {[...STARS].reverse().map((star) => {
          const count = breakdown[star] ?? breakdown[String(star)] ?? 0;
          const percent = reviewCount ? Math.round((count / reviewCount) * 100) : 0;
          return (
            <li key={star} className="flex items-center gap-2 text-sm text-gray-600">
              <span className="w-12 shrink-0">{star} star</span>
              <span className="h-2 flex-1 overflow-hidden rounded-full bg-gray-200">
                <span
                  className="block h-full rounded-full bg-amber-400"
                  style={{ width: `${percent}%` }}
                />
              </span>
              <span className="w-8 shrink-0 text-right">{count}</span>
            </li>
          );
        })}
      </ul>
    </div>
  );
}
