import { Link } from 'react-router-dom';

/**
 * "Write a review" link for a delivered order item. `to` is the product page path
 * (for example `/products/${item.productId}`); the hash opens the review form there.
 */
export default function WriteReviewLink({ to }) {
  return (
    <Link
      to={`${to}#write-review`}
      className="text-sm font-medium text-blue-600 hover:underline"
    >
      Write a review
    </Link>
  );
}
