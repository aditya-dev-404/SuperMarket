import { FaStar } from 'react-icons/fa';
import { STARS } from './reviewUi';

function StarRow() {
  return STARS.map((star) => <FaStar key={star} className="shrink-0" aria-hidden="true" />);
}

/** Read-only stars; fractional values (4.3) fill the last star partially. */
export default function StarRating({ value = 0, sizeClass = 'text-base', className = '' }) {
  const clamped = Math.min(5, Math.max(0, Number(value) || 0));
  const filledPercent = (clamped / 5) * 100;

  return (
    <span
      role="img"
      aria-label={`${clamped.toFixed(1)} out of 5 stars`}
      className={`relative inline-flex ${sizeClass} ${className}`}
    >
      <span className="flex text-gray-300">
        <StarRow />
      </span>
      <span
        className="absolute inset-y-0 left-0 flex overflow-hidden text-amber-400"
        style={{ width: `${filledPercent}%` }}
      >
        <StarRow />
      </span>
    </span>
  );
}
