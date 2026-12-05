import { useState } from 'react';
import { FaStar } from 'react-icons/fa';
import { RATING_LABELS, STARS } from './reviewUi';

/** Clickable 1-5 star picker built on radio inputs, so keyboard and screen readers work. */
export default function StarInput({ value, onChange, disabled = false, name = 'rating' }) {
  const [hovered, setHovered] = useState(0);
  const shown = hovered || value;

  return (
    <fieldset disabled={disabled} className="flex items-center gap-1">
      <legend className="sr-only">Rating</legend>
      {STARS.map((star) => (
        <label
          key={star}
          className="cursor-pointer"
          onMouseEnter={() => setHovered(star)}
          onMouseLeave={() => setHovered(0)}
        >
          <input
            type="radio"
            name={name}
            value={star}
            checked={value === star}
            onChange={() => onChange(star)}
            aria-label={`${star} ${star === 1 ? 'star' : 'stars'}`}
            className="peer sr-only"
          />
          <FaStar
            aria-hidden="true"
            className={`rounded text-2xl peer-focus-visible:outline-2 peer-focus-visible:outline-offset-2 peer-focus-visible:outline-blue-500 ${
              star <= shown ? 'text-amber-400' : 'text-gray-300'
            }`}
          />
        </label>
      ))}
      <span className="ml-2 text-sm text-gray-600">{shown ? RATING_LABELS[shown] : ''}</span>
    </fieldset>
  );
}
